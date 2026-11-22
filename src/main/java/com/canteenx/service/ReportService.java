package com.canteenx.service;

import com.canteenx.dao.FoodDAO;
import com.canteenx.dao.InventoryDAO;
import com.canteenx.dao.OrderDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReportService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final FoodDAO foodDAO = new FoodDAO();

    public HashMap<String, Object> getDashboardData() throws SQLException {
        HashMap<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalOrders", orderDAO.getTotalOrderCount());
        dashboard.put("totalRevenue", orderDAO.getTotalRevenue());
        dashboard.put("availableItems", foodDAO.getAvailableFoodItems().size());
        dashboard.put("lowStockCount", inventoryDAO.getLowStockItems().size());
        dashboard.put("pendingOrders", orderDAO.getOrderCountByStatus("PLACED"));
        return dashboard;
    }

    public List<Map<String, Object>> getDailySalesReport(LocalDate date) throws SQLException {
        return orderDAO.getDailySales(date);
    }

    public double getTotalRevenue() throws SQLException {
        return orderDAO.getTotalRevenue();
    }

    public int getTotalCompletedOrders() throws SQLException {
        return orderDAO.getOrderCountByStatus("COMPLETED");
    }

    public List<Map<String, Object>> getPopularItems() throws SQLException {
        return orderDAO.getPopularItems();
    }

    public TreeMap<String, Double> getSalesSummary() throws SQLException {
        TreeMap<String, Double> salesSummary = new TreeMap<>();
        // Get all completed orders and aggregate by date
        var completedOrders = orderDAO.getOrdersByStatus("COMPLETED");
        for (var order : completedOrders) {
            if (order.getOrderDate() != null) {
                String dateKey = order.getOrderDate().toLocalDate().toString();
                salesSummary.merge(dateKey, order.getTotalAmount(), Double::sum);
            }
        }
        return salesSummary;
    }
}
