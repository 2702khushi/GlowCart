package com.glowcart.dao;

import com.glowcart.model.CartItem;
import com.glowcart.model.Product;
import com.glowcart.util.DBConnection;
import com.glowcart.util.DatabaseException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Database operations for the cart table. */
public class CartDAO {

    public List<CartItem> findByUser(int userId) {
        String sql = "SELECT c.quantity, p.product_id, p.product_name, p.price, p.stock, p.image, p.is_active"
                + " FROM cart c JOIN products p ON p.product_id = c.product_id"
                + " WHERE c.user_id = ? ORDER BY c.cart_id";
        List<CartItem> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("product_id"));
                    product.setProductName(rs.getString("product_name"));
                    product.setPrice(rs.getBigDecimal("price"));
                    product.setStock(rs.getInt("stock"));
                    product.setImage(rs.getString("image"));
                    product.setActive(rs.getBoolean("is_active"));
                    CartItem item = new CartItem();
                    item.setProduct(product);
                    item.setQuantity(rs.getInt("quantity"));
                    items.add(item);
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the cart", e);
        }
    }

    /** Quantity of one product in the cart, or 0 if it is not there. */
    public int getQuantity(int userId, int productId) {
        return readNumber("SELECT COALESCE(SUM(quantity), 0) FROM cart WHERE user_id = ? AND product_id = ?",
                userId, productId);
    }

    /** Total number of units in the cart, shown in the header. */
    public int countUnits(int userId) {
        return readNumber("SELECT COALESCE(SUM(quantity), 0) FROM cart WHERE user_id = ?", userId);
    }

    /** Adds the product, or replaces its quantity if it is already in the cart. */
    public void setQuantity(int userId, int productId, int quantity) {
        String sql = "INSERT INTO cart (user_id, product_id, quantity) VALUES (?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE quantity = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.setInt(4, quantity);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the cart", e);
        }
    }

    public void remove(int userId, int productId) {
        String sql = "DELETE FROM cart WHERE user_id = ? AND product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not remove the product from the cart", e);
        }
    }

    public static BigDecimal calculateTotal(List<CartItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    private int readNumber(String sql, int... values) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setInt(i + 1, values[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the cart", e);
        }
    }
}
