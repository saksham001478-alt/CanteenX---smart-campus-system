package com.canteenx.dao;

import com.canteenx.database.DBConnection;
import com.canteenx.model.FoodItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FoodDAO {

    public boolean addFoodItem(FoodItem item) throws SQLException {
        String sql = "INSERT INTO food_items (category_id, name, description, price, is_available) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getCategoryId());
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getDescription());
            stmt.setDouble(4, item.getPrice());
            stmt.setBoolean(5, item.isAvailable());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public List<FoodItem> getAllFoodItems() throws SQLException {
        List<FoodItem> foodItems = new ArrayList<>();
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                     "JOIN categories c ON f.category_id = c.id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                foodItems.add(mapResultSetToFoodItem(rs));
            }
        }
        return foodItems;
    }

    public List<FoodItem> getAvailableFoodItems() throws SQLException {
        List<FoodItem> foodItems = new ArrayList<>();
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                     "JOIN categories c ON f.category_id = c.id WHERE f.is_available = true";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                foodItems.add(mapResultSetToFoodItem(rs));
            }
        }
        return foodItems;
    }

    public FoodItem getFoodItemById(int id) throws SQLException {
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                     "JOIN categories c ON f.category_id = c.id WHERE f.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFoodItem(rs);
                }
            }
        }
        return null;
    }

    public List<FoodItem> searchByName(String keyword) throws SQLException {
        List<FoodItem> foodItems = new ArrayList<>();
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                     "JOIN categories c ON f.category_id = c.id WHERE f.name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    foodItems.add(mapResultSetToFoodItem(rs));
                }
            }
        }
        return foodItems;
    }

    public List<FoodItem> getByCategoryId(int categoryId) throws SQLException {
        List<FoodItem> foodItems = new ArrayList<>();
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                     "JOIN categories c ON f.category_id = c.id WHERE f.category_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    foodItems.add(mapResultSetToFoodItem(rs));
                }
            }
        }
        return foodItems;
    }

    public boolean updateFoodItem(FoodItem item) throws SQLException {
        String sql = "UPDATE food_items SET category_id = ?, name = ?, description = ?, price = ?, is_available = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getCategoryId());
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getDescription());
            stmt.setDouble(4, item.getPrice());
            stmt.setBoolean(5, item.isAvailable());
            stmt.setInt(6, item.getId());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean deleteFoodItem(int id) throws SQLException {
        String sql = "DELETE FROM food_items WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    private FoodItem mapResultSetToFoodItem(ResultSet rs) throws SQLException {
        FoodItem item = new FoodItem();
        item.setId(rs.getInt("id"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setAvailable(rs.getBoolean("is_available"));
        item.setCategoryName(rs.getString("category_name"));
        return item;
    }
}
