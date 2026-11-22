package com.canteenx.dao;

import com.canteenx.database.DBConnection;
import com.canteenx.model.Inventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public boolean addInventory(int foodItemId, int currentStock, int minimumStock) throws SQLException {
        String sql = "INSERT INTO inventory (food_item_id, current_stock, minimum_stock) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, foodItemId);
            stmt.setInt(2, currentStock);
            stmt.setInt(3, minimumStock);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public Inventory getByFoodItemId(int foodItemId) throws SQLException {
        String sql = "SELECT i.*, f.name AS food_item_name FROM inventory i " +
                     "JOIN food_items f ON i.food_item_id = f.id WHERE i.food_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, foodItemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInventory(rs);
                }
            }
        }
        return null;
    }

    public List<Inventory> getAllInventory() throws SQLException {
        List<Inventory> inventoryList = new ArrayList<>();
        String sql = "SELECT i.*, f.name AS food_item_name FROM inventory i " +
                     "JOIN food_items f ON i.food_item_id = f.id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                inventoryList.add(mapResultSetToInventory(rs));
            }
        }
        return inventoryList;
    }

    public boolean updateStock(int foodItemId, int newStock) throws SQLException {
        String sql = "UPDATE inventory SET current_stock = ? WHERE food_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newStock);
            stmt.setInt(2, foodItemId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean deductStock(int foodItemId, int quantity) throws SQLException {
        String sql = "UPDATE inventory SET current_stock = current_stock - ? WHERE food_item_id = ? AND current_stock >= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, foodItemId);
            stmt.setInt(3, quantity);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean restoreStock(int foodItemId, int quantity) throws SQLException {
        String sql = "UPDATE inventory SET current_stock = current_stock + ? WHERE food_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, foodItemId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public List<Inventory> getLowStockItems() throws SQLException {
        List<Inventory> lowStockItems = new ArrayList<>();
        String sql = "SELECT i.*, f.name AS food_item_name FROM inventory i " +
                     "JOIN food_items f ON i.food_item_id = f.id WHERE i.current_stock <= i.minimum_stock";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lowStockItems.add(mapResultSetToInventory(rs));
            }
        }
        return lowStockItems;
    }

    private Inventory mapResultSetToInventory(ResultSet rs) throws SQLException {
        Inventory inventory = new Inventory();
        inventory.setId(rs.getInt("id"));
        inventory.setFoodItemId(rs.getInt("food_item_id"));
        inventory.setFoodItemName(rs.getString("food_item_name"));
        inventory.setCurrentStock(rs.getInt("current_stock"));
        inventory.setMinimumStock(rs.getInt("minimum_stock"));
        return inventory;
    }
}
