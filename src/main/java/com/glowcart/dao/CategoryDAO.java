package com.glowcart.dao;

import com.glowcart.model.Category;
import com.glowcart.util.DBConnection;
import com.glowcart.util.DatabaseException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Database operations for the categories table. */
public class CategoryDAO {

    /** All categories, each with the number of products it contains. */
    public List<Category> findAll() {
        String sql = "SELECT c.category_id, c.category_name, c.description, c.image,"
                + " COUNT(p.product_id) AS product_count"
                + " FROM categories c LEFT JOIN products p ON p.category_id = c.category_id"
                + " GROUP BY c.category_id, c.category_name, c.description, c.image"
                + " ORDER BY c.category_id";
        List<Category> categories = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getInt("category_id"));
                category.setCategoryName(rs.getString("category_name"));
                category.setDescription(rs.getString("description"));
                category.setImage(rs.getString("image"));
                category.setProductCount(rs.getInt("product_count"));
                categories.add(category);
            }
            return categories;
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the categories", e);
        }
    }

    public Category findById(int categoryId) {
        for (Category category : findAll()) {
            if (category.getCategoryId() == categoryId) {
                return category;
            }
        }
        return null;
    }

    /** Returns false if another category already has this name. */
    public boolean insert(Category category) {
        String sql = "INSERT INTO categories (category_name, description, image) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setString(3, category.getImage());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Could not add the category", e);
        }
    }

    /** Returns false if another category already has this name. */
    public boolean update(Category category) {
        String sql = "UPDATE categories SET category_name = ?, description = ?, image = ? WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setString(3, category.getImage());
            ps.setInt(4, category.getCategoryId());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the category", e);
        }
    }

    /** Returns false if the category still has products (the foreign key blocks the delete). */
    public boolean delete(int categoryId) {
        String sql = "DELETE FROM categories WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete the category", e);
        }
    }
}
