package com.glowcart.dao;

import com.glowcart.model.Product;
import com.glowcart.util.DBConnection;
import com.glowcart.util.DatabaseException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Database operations for the products and product_skin_types tables. */
public class ProductDAO {

    /**
     * Every product query starts with this text. The two sub-queries add:
     * skin_types - the skin types joined as one text, for example "Normal,Dry"
     * units_sold - quantity sold in all orders that were not cancelled
     */
    private static final String SELECT_PRODUCT =
            "SELECT p.*, c.category_name,"
            + " (SELECT GROUP_CONCAT(s.skin_type ORDER BY s.skin_type) FROM product_skin_types s"
            + "   WHERE s.product_id = p.product_id) AS skin_types,"
            + " (SELECT COALESCE(SUM(oi.quantity), 0) FROM order_items oi"
            + "   JOIN orders o ON o.order_id = oi.order_id"
            + "   WHERE oi.product_id = p.product_id AND o.status <> 'Cancelled') AS units_sold"
            + " FROM products p JOIN categories c ON c.category_id = p.category_id";

    // ------------------------------------------------------------------
    // Customer pages
    // ------------------------------------------------------------------

    /**
     * Products for the shop page. Empty text or 0 means "no filter".
     * The page number starts at 1.
     */
    public List<Product> search(String name, int categoryId, String skinType, String sort, int page, int pageSize) {
        List<Object> values = new ArrayList<>();
        String sql = SELECT_PRODUCT + buildFilter(name, categoryId, skinType, values)
                + " ORDER BY " + getSortColumn(sort) + " LIMIT ? OFFSET ?";
        values.add(pageSize);
        values.add((page - 1) * pageSize);
        return findList(sql, values.toArray());
    }

    /** Number of products that match the same filters. Used to calculate the number of pages. */
    public int countSearch(String name, int categoryId, String skinType) {
        List<Object> values = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM products p" + buildFilter(name, categoryId, skinType, values);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setValues(ps, values.toArray());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not count the products", e);
        }
    }

    /** Builds the WHERE part. User input is never joined to the SQL: it goes into the values list. */
    private String buildFilter(String name, int categoryId, String skinType, List<Object> values) {
        StringBuilder where = new StringBuilder(" WHERE p.is_active = TRUE");
        if (!name.isEmpty()) {
            where.append(" AND p.product_name LIKE ?");
            values.add(toLikeText(name));
        }
        if (categoryId > 0) {
            where.append(" AND p.category_id = ?");
            values.add(categoryId);
        }
        if (!skinType.isEmpty()) {
            where.append(" AND EXISTS (SELECT 1 FROM product_skin_types f"
                    + " WHERE f.product_id = p.product_id AND f.skin_type = ?)");
            values.add(skinType);
        }
        return where.toString();
    }

    /** ORDER BY cannot use a ? parameter, so only these fixed choices are allowed. */
    private String getSortColumn(String sort) {
        switch (sort) {
            case "bestsellers": return "units_sold DESC, p.product_id";
            case "price-low":   return "p.price, p.product_id";
            case "price-high":  return "p.price DESC, p.product_id";
            case "rating":      return "p.rating DESC, p.product_id";
            default:            return "p.created_at DESC, p.product_id DESC"; // newest first
        }
    }

    public List<Product> findBestSellers(int limit) {
        return findList(SELECT_PRODUCT + " WHERE p.is_active = TRUE HAVING units_sold > 0"
                + " ORDER BY units_sold DESC, p.product_id LIMIT ?", limit);
    }

    public List<Product> findNewArrivals(int limit) {
        return findList(SELECT_PRODUCT + " WHERE p.is_active = TRUE"
                + " ORDER BY p.created_at DESC, p.product_id DESC LIMIT ?", limit);
    }

    public List<Product> findFeatured(int limit) {
        return findList(SELECT_PRODUCT + " WHERE p.is_active = TRUE AND p.is_featured = TRUE"
                + " ORDER BY p.rating DESC, p.product_id LIMIT ?", limit);
    }

    /** Other products from the same category, shown on the product details page. */
    public List<Product> findRelated(Product product, int limit) {
        return findList(SELECT_PRODUCT + " WHERE p.is_active = TRUE AND p.category_id = ? AND p.product_id <> ?"
                + " ORDER BY p.rating DESC, p.product_id LIMIT ?",
                product.getCategoryId(), product.getProductId(), limit);
    }

    public List<Product> findWishlist(int userId) {
        return findList(SELECT_PRODUCT + " JOIN wishlist w ON w.product_id = p.product_id"
                + " WHERE w.user_id = ? AND p.is_active = TRUE ORDER BY w.added_at DESC, w.wishlist_id DESC", userId);
    }

    /** Returns the product even if it was deactivated, or null if the id does not exist. */
    public Product findById(int productId) {
        List<Product> products = findList(SELECT_PRODUCT + " WHERE p.product_id = ?", productId);
        return products.isEmpty() ? null : products.get(0);
    }

    // ------------------------------------------------------------------
    // Admin pages
    // ------------------------------------------------------------------

    /** All products, including deactivated ones. */
    public List<Product> findForAdmin(String name) {
        return findList(SELECT_PRODUCT + " WHERE p.product_name LIKE ? ORDER BY p.product_id DESC", toLikeText(name));
    }

    /** Active products, lowest stock first. */
    public List<Product> findForStockPage(boolean onlyLowStock) {
        String filter = onlyLowStock ? " AND p.stock <= p.low_stock_limit" : "";
        return findList(SELECT_PRODUCT + " WHERE p.is_active = TRUE" + filter + " ORDER BY p.stock, p.product_id");
    }

    /** Saves the product and its skin types in one transaction. */
    public void insert(Product product) {
        String sql = "INSERT INTO products (category_id, product_name, description, price, low_stock_limit, image,"
                + " ingredients, key_ingredients, is_featured, stock) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                setProductValues(ps, product);
                ps.setInt(10, product.getStock());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    product.setProductId(keys.getInt(1));
                }
                insertSkinTypes(con, product);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not add the product", e);
        }
    }

    /** Updates everything except stock, which has its own page. */
    public void update(Product product) {
        String sql = "UPDATE products SET category_id = ?, product_name = ?, description = ?, price = ?,"
                + " low_stock_limit = ?, image = ?, ingredients = ?, key_ingredients = ?, is_featured = ?"
                + " WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql);
                 PreparedStatement delete = con.prepareStatement(
                         "DELETE FROM product_skin_types WHERE product_id = ?")) {
                setProductValues(ps, product);
                ps.setInt(10, product.getProductId());
                ps.executeUpdate();
                // Replace the old skin types with the new selection
                delete.setInt(1, product.getProductId());
                delete.executeUpdate();
                insertSkinTypes(con, product);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the product", e);
        }
    }

    /** Hides a product from the shop (false) or shows it again (true). */
    public void setActive(int productId, boolean active) {
        String sql = "UPDATE products SET is_active = ? WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not change the product", e);
        }
    }

    /**
     * Changes the stock only if it is still the number the admin saw on the page.
     * Returns false if a customer order changed it in the meantime.
     */
    public boolean updateStock(int productId, int oldStock, int newStock) {
        if (oldStock == newStock) {
            return true;
        }
        String sql = "UPDATE products SET stock = ? WHERE product_id = ? AND stock = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            ps.setInt(3, oldStock);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the stock", e);
        }
    }

    // ------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------

    private void setProductValues(PreparedStatement ps, Product product) throws SQLException {
        ps.setInt(1, product.getCategoryId());
        ps.setString(2, product.getProductName());
        ps.setString(3, product.getDescription());
        ps.setBigDecimal(4, product.getPrice());
        ps.setInt(5, product.getLowStockLimit());
        ps.setString(6, product.getImage());
        ps.setString(7, product.getIngredients());
        ps.setString(8, product.getKeyIngredients());
        ps.setBoolean(9, product.isFeatured());
    }

    private void insertSkinTypes(Connection con, Product product) throws SQLException {
        String sql = "INSERT INTO product_skin_types (product_id, skin_type) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (String skinType : product.getSkinTypes()) {
                ps.setInt(1, product.getProductId());
                ps.setString(2, skinType);
                ps.executeUpdate();
            }
        }
    }

    /** Runs a SELECT and converts every row to a Product. */
    private List<Product> findList(String sql, Object... values) {
        List<Product> products = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setValues(ps, values);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(readProduct(rs));
                }
            }
            return products;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the products", e);
        }
    }

    private void setValues(PreparedStatement ps, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]); // JDBC parameters start at 1
        }
    }

    private Product readProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setCategoryName(rs.getString("category_name"));
        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        product.setLowStockLimit(rs.getInt("low_stock_limit"));
        product.setImage(rs.getString("image"));
        product.setIngredients(rs.getString("ingredients"));
        product.setKeyIngredients(rs.getString("key_ingredients"));
        product.setRating(rs.getBigDecimal("rating"));
        product.setRatingCount(rs.getInt("rating_count"));
        product.setFeatured(rs.getBoolean("is_featured"));
        product.setActive(rs.getBoolean("is_active"));
        product.setUnitsSold(rs.getInt("units_sold"));
        String skinTypes = rs.getString("skin_types");
        product.setSkinTypes(skinTypes == null ? new ArrayList<>() : Arrays.asList(skinTypes.split(",")));
        return product;
    }

    /** Adds % for a "contains" search and escapes the special characters % and _. */
    private String toLikeText(String text) {
        return "%" + text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
