package com.glowcart.dao;

import com.glowcart.util.DBConnection;
import com.glowcart.util.DatabaseException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/** Database operations for the wishlist table. */
public class WishlistDAO {

    /**
     * Products saved by a customer: product id -> true.
     * A Map lets a JSP check quickly whether to show a filled heart.
     */
    public Map<Integer, Boolean> findProductIds(int userId) {
        String sql = "SELECT w.product_id FROM wishlist w JOIN products p ON p.product_id = w.product_id"
                + " WHERE w.user_id = ? AND p.is_active = TRUE";
        Map<Integer, Boolean> productIds = new HashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productIds.put(rs.getInt("product_id"), true);
                }
            }
            return productIds;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the wishlist", e);
        }
    }

    /** INSERT IGNORE does nothing if the product is already saved. */
    public void add(int userId, int productId) {
        execute("INSERT IGNORE INTO wishlist (user_id, product_id) VALUES (?, ?)", userId, productId);
    }

    public void remove(int userId, int productId) {
        execute("DELETE FROM wishlist WHERE user_id = ? AND product_id = ?", userId, productId);
    }

    private void execute(String sql, int userId, int productId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the wishlist", e);
        }
    }
}
