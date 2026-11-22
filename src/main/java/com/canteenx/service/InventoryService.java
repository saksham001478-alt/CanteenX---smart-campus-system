package com.canteenx.service;

import com.canteenx.dao.InventoryDAO;
import com.canteenx.model.Inventory;

import java.sql.SQLException;
import java.util.List;

public class InventoryService {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public boolean addStock(int foodItemId, int currentStock, int minimumStock) throws SQLException {
        if (currentStock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (minimumStock < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative.");
        }
        return inventoryDAO.addInventory(foodItemId, currentStock, minimumStock);
    }

    public boolean updateStock(int foodItemId, int newStock) throws SQLException {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        return inventoryDAO.updateStock(foodItemId, newStock);
    }

    public List<Inventory> getAllInventory() throws SQLException {
        return inventoryDAO.getAllInventory();
    }

    public List<Inventory> getLowStockAlerts() throws SQLException {
        return inventoryDAO.getLowStockItems();
    }

    public Inventory getInventoryByFoodItemId(int foodItemId) throws SQLException {
        return inventoryDAO.getByFoodItemId(foodItemId);
    }
}
