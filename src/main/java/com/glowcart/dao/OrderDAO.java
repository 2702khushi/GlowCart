package com.glowcart.dao;

import com.glowcart.model.CartItem;
import com.glowcart.model.Order;
import com.glowcart.model.OrderItem;
import com.glowcart.model.Product;
import com.glowcart.util.DBConnection;
import com.glowcart.util.DatabaseException;
import com.glowcart.util.OrderException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Database operations for the orders and order_items tables. */
public class OrderDAO {

    private static final String SELECT_ORDER =
            "SELECT o.*, u.email,"
            + " (SELECT SUM(oi.quantity) FROM order_items oi WHERE oi.order_id = o.order_id) AS item_count"
            + " FROM orders o JOIN users u ON u.user_id = o.user_id";

    // ------------------------------------------------------------------
    // Placing an order
    // ------------------------------------------------------------------

    /**
     * Turns the customer's cart into an order. All steps run in one transaction:
     * either everything is saved, or nothing changes.
     *
     * @param shownTotal the total the customer saw on the checkout page
     * @return the new order id
     */
    public int placeOrder(Order order, BigDecimal shownTotal) throws OrderException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false); // start the transaction
            try {
                // 1. Read the cart and lock the rows, so no one else can take the same stock
                List<CartItem> items = readCartAndLock(con, order.getUserId());
                checkItems(items);

                // 2. The price may have changed after the checkout page was opened
                BigDecimal total = CartDAO.calculateTotal(items);
                if (shownTotal == null || total.compareTo(shownTotal) != 0) {
                    throw new OrderException("The total changed while you were checking out."
                            + " Please check the new total and place the order again.");
                }

                // 3. Save the order, then its items, and reduce the stock
                order.setTotalAmount(total);
                int orderId = insertOrder(con, order);
                for (CartItem item : items) {
                    insertItem(con, orderId, item);
                    changeStock(con, item.getProduct().getProductId(), -item.getQuantity());
                }

                // 4. Empty the cart
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE user_id = ?")) {
                    ps.setInt(1, order.getUserId());
                    ps.executeUpdate();
                }
                con.commit(); // save everything
                return orderId;
            } catch (SQLException | OrderException e) {
                con.rollback(); // undo everything
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not place the order", e);
        }
    }

    private List<CartItem> readCartAndLock(Connection con, int userId) throws SQLException {
        String sql = "SELECT c.quantity, p.product_id, p.product_name, p.price, p.stock, p.is_active"
                + " FROM cart c JOIN products p ON p.product_id = c.product_id"
                + " WHERE c.user_id = ? ORDER BY p.product_id FOR UPDATE";
        List<CartItem> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("product_id"));
                    product.setProductName(rs.getString("product_name"));
                    product.setPrice(rs.getBigDecimal("price"));
                    product.setStock(rs.getInt("stock"));
                    product.setActive(rs.getBoolean("is_active"));
                    CartItem item = new CartItem();
                    item.setProduct(product);
                    item.setQuantity(rs.getInt("quantity"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private void checkItems(List<CartItem> items) throws OrderException {
        if (items.isEmpty()) {
            throw new OrderException("Your cart is empty.");
        }
        for (CartItem item : items) {
            Product product = item.getProduct();
            if (!product.isActive()) {
                throw new OrderException(product.getProductName() + " is no longer sold. Remove it to continue.");
            }
            if (product.getStock() < item.getQuantity()) {
                throw new OrderException("Only " + product.getStock() + " of " + product.getProductName()
                        + " left in stock. Update the quantity to continue.");
            }
        }
    }

    private int insertOrder(Connection con, Order order) throws SQLException {
        String sql = "INSERT INTO orders (user_id, customer_name, phone, delivery_address, total_amount)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setString(2, order.getCustomerName());
            ps.setString(3, order.getPhone());
            ps.setString(4, order.getDeliveryAddress());
            ps.setBigDecimal(5, order.getTotalAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertItem(Connection con, int orderId, CartItem item) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, product_name, price, quantity)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, item.getProduct().getProductId());
            ps.setString(3, item.getProduct().getProductName());
            ps.setBigDecimal(4, item.getProduct().getPrice());
            ps.setInt(5, item.getQuantity());
            ps.executeUpdate();
        }
    }

    /** Adds the change to the stock. A negative change reduces the stock. */
    private void changeStock(Connection con, int productId, int change) throws SQLException {
        String sql = "UPDATE products SET stock = stock + ? WHERE product_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, change);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    // Changing the status
    // ------------------------------------------------------------------

    /** The admin moves an order forward or cancels it. */
    public void updateStatus(int orderId, String newStatus) throws OrderException {
        changeStatus(orderId, 0, newStatus);
    }

    /** A customer cancels their own order. */
    public void cancelByCustomer(int orderId, int userId) throws OrderException {
        changeStatus(orderId, userId, "Cancelled");
    }

    /**
     * Changes the status in one transaction. Cancelling also puts the stock back.
     * userId is 0 when the admin makes the change.
     */
    private void changeStatus(int orderId, int userId, String newStatus) throws OrderException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Order order = readStatusAndLock(con, orderId);
                if (order == null || (userId > 0 && order.getUserId() != userId)) {
                    throw new OrderException("This order was not found.");
                }
                if (userId > 0 && !order.isCancellableByCustomer()) {
                    throw new OrderException("This order is already " + order.getStatus().toLowerCase()
                            + ", so it can no longer be cancelled.");
                }
                if (!order.getNextStatuses().contains(newStatus)) {
                    throw new OrderException("An order that is " + order.getStatus().toLowerCase()
                            + " cannot be changed to that status.");
                }
                try (PreparedStatement ps = con.prepareStatement("UPDATE orders SET status = ? WHERE order_id = ?")) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }
                if (newStatus.equals("Cancelled")) {
                    for (OrderItem item : findItems(con, orderId)) {
                        changeStock(con, item.getProductId(), item.getQuantity());
                    }
                }
                con.commit();
            } catch (SQLException | OrderException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not change the order", e);
        }
    }

    /** FOR UPDATE locks the order, so it cannot be cancelled twice at the same moment. */
    private Order readStatusAndLock(Connection con, int orderId) throws SQLException {
        String sql = "SELECT user_id, status FROM orders WHERE order_id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Order order = new Order();
                order.setUserId(rs.getInt("user_id"));
                order.setStatus(rs.getString("status"));
                return order;
            }
        }
    }

    // ------------------------------------------------------------------
    // Reading orders
    // ------------------------------------------------------------------

    public List<Order> findByUser(int userId) {
        return findList(SELECT_ORDER + " WHERE o.user_id = ? ORDER BY o.order_date DESC, o.order_id DESC", userId);
    }

    /** All orders for the admin. Empty text means every status. */
    public List<Order> findByStatus(String status) {
        return findList(SELECT_ORDER + " WHERE ? = '' OR o.status = ?"
                + " ORDER BY o.order_date DESC, o.order_id DESC", status, status);
    }

    public List<Order> findRecent(int limit) {
        return findList(SELECT_ORDER + " ORDER BY o.order_date DESC, o.order_id DESC LIMIT ?", limit);
    }

    /** One order with its items, or null if it does not exist. */
    public Order findById(int orderId) {
        List<Order> orders = findList(SELECT_ORDER + " WHERE o.order_id = ?", orderId);
        if (orders.isEmpty()) {
            return null;
        }
        Order order = orders.get(0);
        try (Connection con = DBConnection.getConnection()) {
            order.setItems(findItems(con, orderId));
            return order;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the order items", e);
        }
    }

    private List<OrderItem> findItems(Connection con, int orderId) throws SQLException {
        String sql = "SELECT oi.product_id, oi.product_name, oi.price, oi.quantity, p.image, p.is_active"
                + " FROM order_items oi JOIN products p ON p.product_id = oi.product_id"
                + " WHERE oi.order_id = ? ORDER BY oi.product_id";
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setPrice(rs.getBigDecimal("price"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setImage(rs.getString("image"));
                    item.setProductActive(rs.getBoolean("is_active"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private List<Order> findList(String sql, Object... values) {
        List<Order> orders = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setCustomerName(rs.getString("customer_name"));
                    order.setEmail(rs.getString("email"));
                    order.setPhone(rs.getString("phone"));
                    order.setDeliveryAddress(rs.getString("delivery_address"));
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setStatus(rs.getString("status"));
                    order.setOrderDate(rs.getTimestamp("order_date"));
                    order.setItemCount(rs.getInt("item_count"));
                    orders.add(order);
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the orders", e);
        }
    }
}
