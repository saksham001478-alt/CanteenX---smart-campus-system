package com.canteenx.service;

import com.canteenx.dao.InventoryDAO;
import com.canteenx.dao.OrderDAO;
import com.canteenx.exceptions.InsufficientStockException;
import com.canteenx.exceptions.InvalidOrderException;
import com.canteenx.model.Inventory;
import com.canteenx.model.Order;
import com.canteenx.model.OrderItem;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private static final Object INVENTORY_LOCK = new Object();

    public Order placeOrder(int userId, List<OrderItem> items) throws InsufficientStockException, InvalidOrderException, SQLException {
        // Validate items
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item.");
        }

        // Generate unique order token
        String orderToken = "CX-" + System.currentTimeMillis() % 100000;

        synchronized (INVENTORY_LOCK) {
            // Check stock availability for each item
            for (OrderItem item : items) {
                Inventory inventory = inventoryDAO.getByFoodItemId(item.getFoodItemId());
                if (inventory == null) {
                    throw new InsufficientStockException("No inventory record found for food item ID: " + item.getFoodItemId());
                }
                if (inventory.getCurrentStock() < item.getQuantity()) {
                    throw new InsufficientStockException(
                            "Insufficient stock for '" + item.getFoodItemName() +
                            "'. Available: " + inventory.getCurrentStock() +
                            ", Requested: " + item.getQuantity());
                }
            }

            // Deduct stock for each item
            for (OrderItem item : items) {
                boolean deducted = inventoryDAO.deductStock(item.getFoodItemId(), item.getQuantity());
                if (!deducted) {
                    throw new InsufficientStockException("Failed to deduct stock for food item: " + item.getFoodItemName());
                }
            }
        }

        // Create the order
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderToken(orderToken);
        order.setStatus("PLACED");
        order.setOrderDate(LocalDateTime.now());

        for (OrderItem item : items) {
            order.addItem(item);
        }

        order.setTotalAmount(order.calculateTotal());

        // Persist the order
        boolean created = orderDAO.createOrder(order);
        if (!created) {
            throw new SQLException("Failed to create order. Please try again.");
        }

        return order;
    }

    public List<Order> getStudentOrders(int userId) throws SQLException {
        return orderDAO.getOrdersByUserId(userId);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.getAllOrders();
    }

    public Order getOrderByToken(String token) throws SQLException {
        return orderDAO.getOrderByToken(token);
    }

    public Order getOrderById(int orderId) throws SQLException {
        return orderDAO.getOrderById(orderId);
    }

    public boolean updateOrderStatus(int orderId, String status) throws SQLException {
        return orderDAO.updateOrderStatus(orderId, status);
    }

    public void cancelOrder(int orderId) throws SQLException, InvalidOrderException {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new InvalidOrderException("Order with ID " + orderId + " not found.");
        }

        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new InvalidOrderException("Order is already cancelled.");
        }

        if ("COMPLETED".equalsIgnoreCase(order.getStatus())) {
            throw new InvalidOrderException("Cannot cancel a completed order.");
        }

        // Restore inventory for each item
        for (OrderItem item : order.getItems()) {
            inventoryDAO.restoreStock(item.getFoodItemId(), item.getQuantity());
        }

        // Update order status to CANCELLED
        orderDAO.updateOrderStatus(orderId, "CANCELLED");
    }
}
