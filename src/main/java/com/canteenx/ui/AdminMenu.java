package com.canteenx.ui;

import com.canteenx.database.CanteenDataManager;
import com.canteenx.exceptions.InvalidOrderException;
import com.canteenx.model.Admin;
import com.canteenx.model.FoodItem;
import com.canteenx.model.Order;
import com.canteenx.model.OrderItem;
import com.canteenx.util.InputValidator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Administrator Dashboard Menu.
 * Demonstrates:
 * - PriorityQueue (ordered by lowest stock items first for low-stock alerts)
 * - HashMap & ArrayList traversal
 * - File I/O (exporting sales report to reports/sales_report.txt)
 * - Order lifecycle state transitions
 */
public class AdminMenu {

    private final Scanner scanner;
    private final Admin admin;
    private final CanteenDataManager dataManager;

    public AdminMenu(Scanner scanner, Admin admin) {
        this.scanner = scanner;
        this.admin = admin;
        this.dataManager = CanteenDataManager.getInstance();
    }

    public void display() {
        boolean active = true;

        while (active) {
            System.out.println();
            System.out.println("========================================");
            System.out.println("           ADMIN DASHBOARD              ");
            System.out.println("  Logged in: " + admin.getName() + " (ADMIN)");
            System.out.println("========================================");
            System.out.println("  1. View Dashboard & Quick Stats");
            System.out.println("  2. View All Food Items & Stock");
            System.out.println("  3. Add New Food Item");
            System.out.println("  4. Update Stock Quantity");
            System.out.println("  5. View Low Stock Alerts (PriorityQueue)");
            System.out.println("  6. Manage Orders (Update Status / Cancel)");
            System.out.println("  7. Export Sales Report to File");
            System.out.println("  8. Logout");
            System.out.println();
            System.out.print("  Enter choice (1-8): ");

            int choice = InputValidator.readIntChoice(scanner);

            switch (choice) {
                case 1:
                    showDashboard();
                    break;
                case 2:
                    viewAllFood();
                    break;
                case 3:
                    addFoodItem();
                    break;
                case 4:
                    updateStock();
                    break;
                case 5:
                    showLowStockAlerts();
                    break;
                case 6:
                    manageOrders();
                    break;
                case 7:
                    exportSalesReport();
                    break;
                case 8:
                    System.out.println("\n  Logged out of Admin session.");
                    active = false;
                    break;
                default:
                    System.out.println("\n  [ERROR] Please enter a valid number (1-8).");
            }
        }
    }

    private void showDashboard() {
        List<Order> orders = dataManager.getAllOrders();
        List<FoodItem> food = dataManager.getAllFoodItems();

        int lowStockCount = 0;
        for (FoodItem item : food) {
            if (item.getStock() <= 5) {
                lowStockCount++;
            }
        }

        System.out.println("\n================ CANTEEN METRICS ================");
        System.out.printf("  Total Orders Placed     : %d%n", orders.size());
        System.out.printf("  Total Revenue Collected : Rs %.2f%n", dataManager.getTotalSales());
        System.out.printf("  Active Food Items       : %d%n", food.size());
        System.out.printf("  Low Stock Warnings (<=5): %d%n", lowStockCount);
        System.out.println("=================================================");
    }

    private void viewAllFood() {
        List<FoodItem> list = dataManager.getAllFoodItems();
        System.out.println("\n================ CURRENT MENU & INVENTORY ================");
        System.out.printf("  %-4s %-22s %-12s %-10s %-8s%n", "ID", "Name", "Category", "Price", "Stock");
        System.out.println("  ------------------------------------------------------------");
        for (FoodItem item : list) {
            System.out.printf("  %-4d %-22s %-12s Rs %-7.2f %-8d%n",
                    item.getId(),
                    item.getName(),
                    item.getCategoryName() != null ? item.getCategoryName() : "General",
                    item.getPrice(),
                    item.getStock());
        }
        System.out.println("  ------------------------------------------------------------");
    }

    private void addFoodItem() {
        System.out.println("\n--- Add New Food Item ---");
        System.out.print("  Item Name (e.g. Paneer Roll): ");
        String name = scanner.nextLine().trim();

        System.out.print("  Category (Breakfast/Lunch/Snacks/Beverages): ");
        String category = scanner.nextLine().trim();

        System.out.print("  Price in INR: ");
        double price = InputValidator.readDouble(scanner);

        System.out.print("  Initial Stock Count: ");
        int stock = InputValidator.readIntChoice(scanner);

        if (name.isEmpty() || price <= 0 || stock < 0) {
            System.out.println("  [ERROR] Invalid food item details.");
            return;
        }

        dataManager.addFoodItem(name, category, price, stock);
        System.out.println("  [SUCCESS] Added '" + name + "' to the canteen catalog!");
    }

    private void updateStock() {
        System.out.print("\n  Enter Food Item ID to update: ");
        int id = InputValidator.readIntChoice(scanner);

        FoodItem item = dataManager.getFoodItemById(id);
        if (item == null) {
            System.out.println("  [ERROR] Food Item ID not found.");
            return;
        }

        System.out.println("  Current Stock for '" + item.getName() + "': " + item.getStock());
        System.out.print("  Enter New Stock Quantity: ");
        int newStock = InputValidator.readIntChoice(scanner);

        if (newStock < 0) {
            System.out.println("  [ERROR] Stock cannot be negative.");
            return;
        }

        dataManager.updateStock(id, newStock);
        System.out.println("  [SUCCESS] Stock updated to " + newStock + " units.");
    }

    /**
     * Demonstrating PriorityQueue (Lec 6-7).
     * Items with lower stock receive highest priority in the queue.
     */
    private void showLowStockAlerts() {
        List<FoodItem> all = dataManager.getAllFoodItems();

        // PriorityQueue ordered by current stock ascending (lowest stock first)
        PriorityQueue<FoodItem> lowStockPQ = new PriorityQueue<>(
                Comparator.comparingInt(FoodItem::getStock)
        );

        for (FoodItem item : all) {
            if (item.getStock() <= 10) { // Alert threshold
                lowStockPQ.add(item);
            }
        }

        System.out.println("\n========= LOW STOCK ALERTS (PriorityQueue Demo) =========");
        if (lowStockPQ.isEmpty()) {
            System.out.println("  [OK] All food items have sufficient inventory.");
        } else {
            System.out.printf("  %-10s %-22s %-10s%n", "Priority", "Item Name", "Current Stock");
            System.out.println("  ------------------------------------------------");
            int rank = 1;
            while (!lowStockPQ.isEmpty()) {
                FoodItem item = lowStockPQ.poll(); // Pulls lowest stock item first
                System.out.printf("  #%-9d %-22s %-10d%n", rank++, item.getName(), item.getStock());
            }
        }
        System.out.println("=========================================================");
    }

    private void manageOrders() {
        List<Order> orders = dataManager.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("\n  [INFO] No orders have been placed yet.");
            return;
        }

        System.out.println("\n====================== ALL ORDERS ======================");
        System.out.printf("  %-4s %-12s %-16s %-10s %-12s%n", "ID", "Token", "Student", "Amount", "Status");
        System.out.println("  --------------------------------------------------------");
        for (Order o : orders) {
            System.out.printf("  %-4d %-12s %-16s Rs %-7.2f %-12s%n",
                    o.getId(), o.getOrderToken(), o.getStudentName(), o.getTotalAmount(), o.getStatus());
        }
        System.out.println("  --------------------------------------------------------");

        System.out.print("\n  Enter Order ID to update (or 0 to return): ");
        int ordId = InputValidator.readIntChoice(scanner);
        if (ordId == 0) return;

        Order o = dataManager.getOrderById(ordId);
        if (o == null) {
            System.out.println("  [ERROR] Order ID not found.");
            return;
        }

        System.out.println("  Current Status: " + o.getStatus());
        System.out.println("  Select New Status:");
        System.out.println("    1. PREPARING");
        System.out.println("    2. READY");
        System.out.println("    3. COMPLETED");
        System.out.println("    4. CANCEL (Restores Stock)");
        System.out.print("  Enter choice (1-4): ");

        int statusChoice = InputValidator.readIntChoice(scanner);
        try {
            switch (statusChoice) {
                case 1:
                    dataManager.updateOrderStatus(ordId, "PREPARING");
                    System.out.println("  [SUCCESS] Order marked as PREPARING.");
                    break;
                case 2:
                    dataManager.updateOrderStatus(ordId, "READY");
                    System.out.println("  [SUCCESS] Order marked as READY.");
                    break;
                case 3:
                    dataManager.updateOrderStatus(ordId, "COMPLETED");
                    System.out.println("  [SUCCESS] Order marked as COMPLETED.");
                    break;
                case 4:
                    dataManager.cancelOrder(ordId);
                    System.out.println("  [SUCCESS] Order cancelled and inventory restored!");
                    break;
                default:
                    System.out.println("  [ERROR] Invalid option.");
            }
        } catch (InvalidOrderException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }

    /**
     * Demonstrates File Handling (File I/O).
     * Writes sales report to reports/sales_report.txt using PrintWriter and FileWriter.
     */
    private void exportSalesReport() {
        File dir = new File("reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File file = new File(dir, "sales_report.txt");
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("============================================================");
            writer.println("               CANTEENX SALES & REVENUE REPORT              ");
            writer.println("           Generated on: " + LocalDateTime.now());
            writer.println("============================================================");
            writer.println();

            List<Order> orders = dataManager.getAllOrders();
            writer.printf("%-6s %-14s %-20s %-12s %-12s%n", "ID", "Token", "Student", "Amount", "Status");
            writer.println("------------------------------------------------------------");

            double totalRevenue = 0.0;
            int completedCount = 0;

            for (Order o : orders) {
                writer.printf("%-6d %-14s %-20s Rs %-9.2f %-12s%n",
                        o.getId(), o.getOrderToken(), o.getStudentName(), o.getTotalAmount(), o.getStatus());
                if ("COMPLETED".equalsIgnoreCase(o.getStatus())) {
                    totalRevenue += o.getTotalAmount();
                    completedCount++;
                }
            }

            writer.println("------------------------------------------------------------");
            writer.printf("Total Orders Placed     : %d%n", orders.size());
            writer.printf("Total Completed Orders  : %d%n", completedCount);
            writer.printf("Total Revenue Generated : Rs %.2f%n", totalRevenue);
            writer.println("============================================================");

            System.out.println("\n  [SUCCESS] Sales report saved to: reports/sales_report.txt");
        } catch (IOException e) {
            System.out.println("\n  [ERROR] Failed to export sales report: " + e.getMessage());
        }
    }
}
