package com.canteenx.ui;

import com.canteenx.exceptions.FoodNotFoundException;
import com.canteenx.exceptions.InvalidOrderException;
import com.canteenx.model.Admin;
import com.canteenx.model.Category;
import com.canteenx.model.FoodItem;
import com.canteenx.model.Inventory;
import com.canteenx.model.Order;
import com.canteenx.model.OrderItem;
import com.canteenx.model.WastageRecord;
import com.canteenx.service.FoodService;
import com.canteenx.service.InventoryService;
import com.canteenx.service.OrderService;
import com.canteenx.service.ReportService;
import com.canteenx.service.WastageService;
import com.canteenx.util.InputValidator;
import com.canteenx.util.ReportExporter;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Terminal UI menu for canteen administrators.
 * Provides dashboard insights, category management, menu management,
 * inventory management with priority low-stock alerts, order lifecycle management,
 * sales analytics with file export, and food wastage tracking.
 *
 * Demonstrates Collections Framework:
 * - HashMap (Dashboard metrics)
 * - LinkedHashSet (Ordered unique category names)
 * - TreeSet (Sorted food item catalog)
 * - PriorityQueue (Inventory low-stock prioritized view)
 * - Queue / LinkedList & Deque (Order processing pipeline)
 * - LinkedHashMap (Order lookup and display)
 * - TreeMap (Date-sorted sales reporting)
 * - ListIterator (Bi-directional sales item traversal)
 */
public class AdminMenu {

    private final Scanner scanner;
    private final Admin admin;
    private final FoodService foodService;
    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final ReportService reportService;
    private final WastageService wastageService;

    public AdminMenu(Scanner scanner, Admin admin) {
        this.scanner = scanner;
        this.admin = admin;
        this.foodService = new FoodService();
        this.orderService = new OrderService();
        this.inventoryService = new InventoryService();
        this.reportService = new ReportService();
        this.wastageService = new WastageService();
    }

    public void display() {
        boolean active = true;

        while (active) {
            printAdminHeader();
            System.out.println("  1. View Dashboard");
            System.out.println("  2. Manage Categories");
            System.out.println("  3. Manage Food Menu");
            System.out.println("  4. Manage Inventory");
            System.out.println("  5. Manage Orders");
            System.out.println("  6. Sales Reports & Analytics");
            System.out.println("  7. Food Wastage Management");
            System.out.println("  8. Logout");
            System.out.println();
            System.out.print("  Enter your choice: ");

            int choice = InputValidator.readIntChoice(scanner);

            switch (choice) {
                case 1:
                    viewDashboard();
                    break;
                case 2:
                    manageCategories();
                    break;
                case 3:
                    manageFoodMenu();
                    break;
                case 4:
                    manageInventory();
                    break;
                case 5:
                    manageOrders();
                    break;
                case 6:
                    salesReports();
                    break;
                case 7:
                    foodWastageManagement();
                    break;
                case 8:
                    System.out.println("\n  Logging out of Administrator session. Goodbye!");
                    active = false;
                    break;
                default:
                    System.out.println("\n  [ERROR] Invalid choice. Please enter 1-8.");
            }
        }
    }

    private void printAdminHeader() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("           ADMIN DASHBOARD              ");
        System.out.println("  Logged in as: " + admin.getName() + " (ADMIN)");
        System.out.println("========================================");
        System.out.println();
    }

    // =========================================================================
    // 1. DASHBOARD (Demonstrates HashMap)
    // =========================================================================
    private void viewDashboard() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("          CANTEEN METRICS OVERVIEW      ");
        System.out.println("========================================");

        try {
            // Demonstrates HashMap usage for key-value dashboard summary
            HashMap<String, Object> data = reportService.getDashboardData();

            System.out.printf("  Total Orders Placed     : %s%n", data.getOrDefault("totalOrders", 0));
            System.out.printf("  Total Revenue Collected : Rs %.2f%n", (Double) data.getOrDefault("totalRevenue", 0.0));
            System.out.printf("  Active Food Items       : %s%n", data.getOrDefault("availableItems", 0));
            System.out.printf("  Low-Stock Warnings      : %s%n", data.getOrDefault("lowStockCount", 0));
            System.out.printf("  Pending Orders (PLACED) : %s%n", data.getOrDefault("pendingOrders", 0));
            System.out.println("========================================");

            int lowStock = (Integer) data.getOrDefault("lowStockCount", 0);
            if (lowStock > 0) {
                System.out.println("  [ALERT] " + lowStock + " item(s) are running low on stock! Check Inventory.");
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Failed to load dashboard: " + e.getMessage());
        }
    }

    // =========================================================================
    // 2. CATEGORY MANAGEMENT (Demonstrates LinkedHashSet)
    // =========================================================================
    private void manageCategories() {
        System.out.println();
        System.out.println("--- CATEGORY MANAGEMENT ---");
        System.out.println("  1. Add Category");
        System.out.println("  2. View All Categories");
        System.out.println("  3. Update Category");
        System.out.println("  4. Delete Category");
        System.out.println("  5. Back");
        System.out.print("  Enter choice: ");

        int choice = InputValidator.readIntChoice(scanner);

        try {
            switch (choice) {
                case 1:
                    System.out.print("  Category Name: ");
                    String name = scanner.nextLine().trim();
                    if (!InputValidator.isNonEmpty(name)) {
                        System.out.println("  [ERROR] Name cannot be empty.");
                        return;
                    }
                    System.out.print("  Description: ");
                    String desc = scanner.nextLine().trim();
                    Category newCat = new Category(0, name, desc, true);
                    foodService.addCategory(newCat);
                    System.out.println("  [SUCCESS] Category '" + name + "' added successfully.");
                    break;

                case 2:
                    List<Category> categories = foodService.getAllCategories();
                    if (categories.isEmpty()) {
                        System.out.println("  [INFO] No categories found.");
                        return;
                    }

                    // Demonstrates LinkedHashSet to maintain unique insertion-ordered category names
                    Set<String> uniqueCategoryNames = new LinkedHashSet<>();
                    System.out.println("\n  --------------------------------------------------");
                    System.out.printf("  %-4s %-20s %-24s%n", "ID", "Name", "Description");
                    System.out.println("  --------------------------------------------------");
                    for (Category cat : categories) {
                        uniqueCategoryNames.add(cat.getName());
                        System.out.printf("  %-4d %-20s %-24s%n", cat.getId(), cat.getName(),
                                cat.getDescription() != null ? cat.getDescription() : "");
                    }
                    System.out.println("  --------------------------------------------------");
                    System.out.println("  Unique category count (LinkedHashSet): " + uniqueCategoryNames.size());
                    break;

                case 3:
                    System.out.print("  Enter Category ID to update: ");
                    int updateId = InputValidator.readIntChoice(scanner);
                    System.out.print("  New Category Name: ");
                    String newName = scanner.nextLine().trim();
                    System.out.print("  New Description: ");
                    String newDesc = scanner.nextLine().trim();
                    Category catToUpdate = new Category(updateId, newName, newDesc, true);
                    boolean updated = foodService.updateCategory(catToUpdate);
                    if (updated) {
                        System.out.println("  [SUCCESS] Category updated.");
                    } else {
                        System.out.println("  [ERROR] Category not found or update failed.");
                    }
                    break;

                case 4:
                    System.out.print("  Enter Category ID to delete: ");
                    int deleteId = InputValidator.readIntChoice(scanner);
                    boolean deleted = foodService.deleteCategory(deleteId);
                    if (deleted) {
                        System.out.println("  [SUCCESS] Category deleted (marked inactive).");
                    } else {
                        System.out.println("  [ERROR] Delete failed. ID may not exist.");
                    }
                    break;

                case 5:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid choice.");
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. FOOD MENU MANAGEMENT (Demonstrates TreeSet & Comparable)
    // =========================================================================
    private void manageFoodMenu() {
        System.out.println();
        System.out.println("--- FOOD MENU MANAGEMENT ---");
        System.out.println("  1. Add Food Item");
        System.out.println("  2. View All Items (Sorted using TreeSet)");
        System.out.println("  3. Update Food Item");
        System.out.println("  4. Toggle Item Availability");
        System.out.println("  5. Delete Food Item");
        System.out.println("  6. Back");
        System.out.print("  Enter choice: ");

        int choice = InputValidator.readIntChoice(scanner);

        try {
            switch (choice) {
                case 1:
                    List<Category> catList = foodService.getAllCategories();
                    if (catList.isEmpty()) {
                        System.out.println("  [ERROR] Please add at least one category before adding food items.");
                        return;
                    }
                    System.out.println("\n  Select Category:");
                    for (Category cat : catList) {
                        System.out.printf("  [%d] %s%n", cat.getId(), cat.getName());
                    }
                    System.out.print("  Enter Category ID: ");
                    int catId = InputValidator.readIntChoice(scanner);

                    System.out.print("  Food Item Name: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("  Description: ");
                    String desc = scanner.nextLine().trim();
                    System.out.print("  Price (Rs): ");
                    double price = InputValidator.readDouble(scanner);

                    if (!InputValidator.isNonEmpty(name) || price <= 0) {
                        System.out.println("  [ERROR] Valid name and positive price required.");
                        return;
                    }

                    FoodItem newItem = new FoodItem(0, catId, name, desc, price, true, "");
                    boolean added = foodService.addFoodItem(newItem);
                    if (added) {
                        System.out.println("  [SUCCESS] Food item '" + name + "' added to catalog.");
                        // Prompt for initial stock
                        System.out.print("  Enter Initial Stock Quantity (default 20): ");
                        int stock = InputValidator.readIntChoice(scanner);
                        if (stock < 0) stock = 20;

                        // Retrieve the created item ID to link initial inventory
                        List<FoodItem> matching = foodService.searchFoodByName(name);
                        if (!matching.isEmpty()) {
                            inventoryService.addStock(matching.get(matching.size() - 1).getId(), stock, 5);
                            System.out.println("  [INFO] Initial stock of " + stock + " units configured in Inventory.");
                        }
                    }
                    break;

                case 2:
                    List<FoodItem> allItems = foodService.getAllFoodItems();
                    if (allItems.isEmpty()) {
                        System.out.println("  [INFO] No food items found in catalog.");
                        return;
                    }

                    // Demonstrates TreeSet: FoodItem implements Comparable<FoodItem> (compares price)
                    // We use TreeSet to automatically display items sorted by price!
                    TreeSet<FoodItem> sortedSet = new TreeSet<>(allItems);

                    System.out.println("\n  ----------------------------------------------------------------------");
                    System.out.printf("  %-4s %-20s %-14s %-10s %-12s%n", "ID", "Name", "Category", "Price", "Available");
                    System.out.println("  ----------------------------------------------------------------------");
                    for (FoodItem item : sortedSet) {
                        System.out.printf("  %-4d %-20s %-14s Rs %-7.2f %-12s%n",
                                item.getId(),
                                item.getName(),
                                item.getCategoryName() != null ? item.getCategoryName() : "General",
                                item.getPrice(),
                                item.isAvailable() ? "YES" : "NO");
                    }
                    System.out.println("  ----------------------------------------------------------------------");
                    System.out.println("  (Items displayed in natural sorted order via TreeSet & Comparable)");
                    break;

                case 3:
                    System.out.print("  Enter Food Item ID to update: ");
                    int editId = InputValidator.readIntChoice(scanner);
                    FoodItem existing = foodService.getFoodItemById(editId);

                    System.out.print("  New Name (Enter to keep '" + existing.getName() + "'): ");
                    String editName = scanner.nextLine().trim();
                    if (InputValidator.isNonEmpty(editName)) existing.setName(editName);

                    System.out.print("  New Description (Enter to keep current): ");
                    String editDesc = scanner.nextLine().trim();
                    if (InputValidator.isNonEmpty(editDesc)) existing.setDescription(editDesc);

                    System.out.print("  New Price (Rs) (Enter -1 to keep Rs " + existing.getPrice() + "): ");
                    double editPrice = InputValidator.readDouble(scanner);
                    if (editPrice > 0) existing.setPrice(editPrice);

                    foodService.updateFoodItem(existing);
                    System.out.println("  [SUCCESS] Food item updated successfully.");
                    break;

                case 4:
                    System.out.print("  Enter Food Item ID: ");
                    int toggleId = InputValidator.readIntChoice(scanner);
                    FoodItem itemToToggle = foodService.getFoodItemById(toggleId);
                    itemToToggle.setAvailable(!itemToToggle.isAvailable());
                    foodService.updateFoodItem(itemToToggle);
                    System.out.println("  [SUCCESS] Availability changed to: " + (itemToToggle.isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));
                    break;

                case 5:
                    System.out.print("  Enter Food Item ID to delete: ");
                    int delId = InputValidator.readIntChoice(scanner);
                    foodService.deleteFoodItem(delId);
                    System.out.println("  [SUCCESS] Food item deleted from menu.");
                    break;

                case 6:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid choice.");
            }
        } catch (FoodNotFoundException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }

    // =========================================================================
    // 4. INVENTORY MANAGEMENT (Demonstrates PriorityQueue & Queue/LinkedList)
    // =========================================================================
    private void manageInventory() {
        System.out.println();
        System.out.println("--- INVENTORY MANAGEMENT ---");
        System.out.println("  1. View Current Inventory");
        System.out.println("  2. Add / Restock Item");
        System.out.println("  3. Set Absolute Stock Quantity");
        System.out.println("  4. View Low Stock Alerts (PriorityQueue)");
        System.out.println("  5. Process Batch Restock Queue (Queue demo)");
        System.out.println("  6. Back");
        System.out.print("  Enter choice: ");

        int choice = InputValidator.readIntChoice(scanner);

        try {
            switch (choice) {
                case 1:
                    List<Inventory> invList = inventoryService.getAllInventory();
                    if (invList.isEmpty()) {
                        System.out.println("  [INFO] No inventory records found.");
                        return;
                    }
                    displayInventoryTable(invList);
                    break;

                case 2:
                    System.out.print("  Enter Food Item ID to restock: ");
                    int restockId = InputValidator.readIntChoice(scanner);
                    System.out.print("  Enter Quantity to add: ");
                    int addQty = InputValidator.readIntChoice(scanner);

                    if (addQty <= 0) {
                        System.out.println("  [ERROR] Quantity to add must be positive.");
                        return;
                    }

                    Inventory current = inventoryService.getInventoryByFoodItemId(restockId);
                    if (current == null) {
                        // Create initial inventory
                        inventoryService.addStock(restockId, addQty, 5);
                        System.out.println("  [SUCCESS] New inventory record created with " + addQty + " units.");
                    } else {
                        int newTotal = current.getCurrentStock() + addQty;
                        inventoryService.updateStock(restockId, newTotal);
                        System.out.println("  [SUCCESS] Restocked. Previous: " + current.getCurrentStock() + ", New Total: " + newTotal);
                    }
                    break;

                case 3:
                    System.out.print("  Enter Food Item ID: ");
                    int setItemId = InputValidator.readIntChoice(scanner);
                    System.out.print("  Enter New Exact Stock Count: ");
                    int exactQty = InputValidator.readIntChoice(scanner);
                    if (exactQty < 0) {
                        System.out.println("  [ERROR] Stock count cannot be negative.");
                        return;
                    }
                    inventoryService.updateStock(setItemId, exactQty);
                    System.out.println("  [SUCCESS] Stock updated to " + exactQty + " units.");
                    break;

                case 4:
                    List<Inventory> lowStockList = inventoryService.getLowStockAlerts();
                    if (lowStockList.isEmpty()) {
                        System.out.println("  [EXCELLENT] All items have healthy stock levels!");
                        return;
                    }

                    // Demonstrates PriorityQueue: items with lower stock get higher priority!
                    PriorityQueue<Inventory> pq = new PriorityQueue<>(
                            Comparator.comparingInt(Inventory::getCurrentStock)
                    );
                    pq.addAll(lowStockList);

                    System.out.println("\n  ========================================================");
                    System.out.println("       LOW STOCK ALERTS (Prioritized by critical stock)   ");
                    System.out.println("  ========================================================");
                    System.out.printf("  %-10s %-20s %-12s %-12s%n", "Severity", "Item Name", "Current", "Min Level");
                    System.out.println("  --------------------------------------------------------");

                    while (!pq.isEmpty()) {
                        Inventory item = pq.poll();
                        String severity = (item.getCurrentStock() == 0) ? "CRITICAL" : "WARNING";
                        System.out.printf("  %-10s %-20s %-12d %-12d%n",
                                severity, item.getFoodItemName(), item.getCurrentStock(), item.getMinimumStock());
                    }
                    System.out.println("  ========================================================");
                    break;

                case 5:
                    // Demonstrates Queue / Deque using LinkedList for batch processing
                    Queue<String> restockQueue = new LinkedList<>();
                    restockQueue.offer("Verifying shelf capacities...");
                    restockQueue.offer("Syncing suppliers for low stock items...");
                    restockQueue.offer("Updating ERP inventory ledger...");

                    System.out.println("\n  Processing background inventory tasks via Queue:");
                    while (!restockQueue.isEmpty()) {
                        String task = restockQueue.poll();
                        System.out.println("    [Queue Processed] -> " + task);
                    }
                    System.out.println("  [DONE] Inventory queue drained cleanly.");
                    break;

                case 6:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid option.");
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        }
    }

    private void displayInventoryTable(List<Inventory> list) {
        System.out.println("\n  ------------------------------------------------------------");
        System.out.printf("  %-4s %-22s %-14s %-12s %-10s%n", "ID", "Food Item", "Current Stock", "Min Stock", "Status");
        System.out.println("  ------------------------------------------------------------");
        for (Inventory inv : list) {
            String status = inv.isLowStock() ? "LOW STOCK" : "OK";
            System.out.printf("  %-4d %-22s %-14d %-12d %-10s%n",
                    inv.getId(), inv.getFoodItemName(), inv.getCurrentStock(), inv.getMinimumStock(), status);
        }
        System.out.println("  ------------------------------------------------------------");
    }

    // =========================================================================
    // 5. ORDER MANAGEMENT (Demonstrates LinkedHashMap)
    // =========================================================================
    private void manageOrders() {
        System.out.println();
        System.out.println("--- ORDER MANAGEMENT ---");
        System.out.println("  1. View All Orders");
        System.out.println("  2. Search Order by Token");
        System.out.println("  3. Update Order Status");
        System.out.println("  4. Cancel Order (Restores Inventory)");
        System.out.println("  5. Back");
        System.out.print("  Enter choice: ");

        int choice = InputValidator.readIntChoice(scanner);

        try {
            switch (choice) {
                case 1:
                    List<Order> orders = orderService.getAllOrders();
                    if (orders.isEmpty()) {
                        System.out.println("  [INFO] No orders recorded yet.");
                        return;
                    }

                    // Demonstrates LinkedHashMap to map token -> Order maintaining order of arrival
                    LinkedHashMap<String, Order> orderMap = new LinkedHashMap<>();
                    for (Order o : orders) {
                        orderMap.put(o.getOrderToken(), o);
                    }

                    System.out.println("\n  ----------------------------------------------------------------------");
                    System.out.printf("  %-4s %-12s %-14s %-10s %-12s%n", "ID", "Token", "Customer", "Amount", "Status");
                    System.out.println("  ----------------------------------------------------------------------");
                    for (Order o : orderMap.values()) {
                        System.out.printf("  %-4d %-12s %-14s Rs %-7.2f %-12s%n",
                                o.getId(),
                                o.getOrderToken(),
                                o.getStudentName() != null ? o.getStudentName() : "Student #" + o.getUserId(),
                                o.getTotalAmount(),
                                o.getStatus());
                    }
                    System.out.println("  ----------------------------------------------------------------------");
                    break;

                case 2:
                    System.out.print("  Enter Order Token (e.g. CX-12345): ");
                    String token = scanner.nextLine().trim();
                    Order order = orderService.getOrderByToken(token);
                    if (order == null) {
                        System.out.println("  [ERROR] No order found with token: " + token);
                        return;
                    }
                    printFullOrder(order);
                    break;

                case 3:
                    System.out.print("  Enter Order ID to update: ");
                    int ordId = InputValidator.readIntChoice(scanner);
                    Order toUpdate = orderService.getOrderById(ordId);
                    if (toUpdate == null) {
                        System.out.println("  [ERROR] Order not found.");
                        return;
                    }

                    System.out.println("  Current Status: " + toUpdate.getStatus());
                    System.out.println("  Select New Status:");
                    System.out.println("    1. PREPARING");
                    System.out.println("    2. READY");
                    System.out.println("    3. COMPLETED");
                    System.out.println("    4. CANCELLED");
                    System.out.print("  Choice: ");

                    int statusChoice = InputValidator.readIntChoice(scanner);
                    String newStatus = null;
                    switch (statusChoice) {
                        case 1: newStatus = "PREPARING"; break;
                        case 2: newStatus = "READY"; break;
                        case 3: newStatus = "COMPLETED"; break;
                        case 4: newStatus = "CANCELLED"; break;
                        default:
                            System.out.println("  [ERROR] Invalid status choice.");
                            return;
                    }

                    if ("CANCELLED".equals(newStatus)) {
                        orderService.cancelOrder(ordId);
                        System.out.println("  [SUCCESS] Order cancelled and inventory restored.");
                    } else {
                        orderService.updateOrderStatus(ordId, newStatus);
                        System.out.println("  [SUCCESS] Order status updated to: " + newStatus);
                    }
                    break;

                case 4:
                    System.out.print("  Enter Order ID to cancel: ");
                    int cancelId = InputValidator.readIntChoice(scanner);
                    orderService.cancelOrder(cancelId);
                    System.out.println("  [SUCCESS] Order #" + cancelId + " has been cancelled. Inventory automatically restored!");
                    break;

                case 5:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid choice.");
            }
        } catch (InvalidOrderException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        }
    }

    private void printFullOrder(Order order) {
        System.out.println("\n  ----------------------------------------");
        System.out.println("             ORDER DETAILS                ");
        System.out.println("  ----------------------------------------");
        System.out.println("  Order ID : " + order.getId());
        System.out.println("  Token    : " + order.getOrderToken());
        System.out.println("  Status   : " + order.getStatus());
        System.out.println("  Date     : " + (order.getOrderDate() != null ? order.getOrderDate() : "N/A"));
        System.out.println("  Items:");
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem oi : order.getItems()) {
                System.out.printf("    - %-20s x %d = Rs %.2f%n", oi.getFoodItemName(), oi.getQuantity(), oi.getSubtotal());
            }
        }
        System.out.printf("  Total    : Rs %.2f%n", order.getTotalAmount());
        System.out.println("  ----------------------------------------");
    }

    // =========================================================================
    // 6. SALES REPORTS (Demonstrates TreeMap, ListIterator, File I/O)
    // =========================================================================
    private void salesReports() {
        System.out.println();
        System.out.println("--- SALES REPORTS & ANALYTICS ---");
        System.out.println("  1. Today's Daily Sales Report");
        System.out.println("  2. Sales Summary by Date (Sorted using TreeMap)");
        System.out.println("  3. Most Popular Food Items");
        System.out.println("  4. Total Completed Orders & Revenue");
        System.out.println("  5. Export Sales Report to File");
        System.out.println("  6. Back");
        System.out.print("  Enter choice: ");

        int choice = InputValidator.readIntChoice(scanner);

        try {
            switch (choice) {
                case 1:
                    LocalDate today = LocalDate.now();
                    List<Map<String, Object>> dailySales = reportService.getDailySalesReport(today);
                    if (dailySales.isEmpty()) {
                        System.out.println("  [INFO] No completed sales recorded for today (" + today + ").");
                        return;
                    }

                    System.out.println("\n  === SALES REPORT FOR TODAY (" + today + ") ===");
                    System.out.printf("  %-22s %-12s %-12s%n", "Item Name", "Quantity", "Revenue");
                    System.out.println("  ------------------------------------------------");

                    // Demonstrates ListIterator traversal over sales entries
                    ListIterator<Map<String, Object>> listIter = dailySales.listIterator();
                    double dailySum = 0;
                    while (listIter.hasNext()) {
                        Map<String, Object> row = listIter.next();
                        String item = row.getOrDefault("item_name", "").toString();
                        int qty = Integer.parseInt(row.getOrDefault("quantity_sold", 0).toString());
                        double rev = Double.parseDouble(row.getOrDefault("revenue", 0.0).toString());
                        dailySum += rev;
                        System.out.printf("  %-22s %-12d Rs %-9.2f%n", item, qty, rev);
                    }
                    System.out.println("  ------------------------------------------------");
                    System.out.printf("  TOTAL TODAY: Rs %.2f%n", dailySum);
                    break;

                case 2:
                    // Demonstrates TreeMap: keys (dates) are naturally sorted chronologically
                    TreeMap<String, Double> summary = reportService.getSalesSummary();
                    if (summary.isEmpty()) {
                        System.out.println("  [INFO] No sales history available yet.");
                        return;
                    }

                    System.out.println("\n  === SALES SUMMARY BY DATE (TreeMap chronological sort) ===");
                    System.out.printf("  %-16s %-14s%n", "Date", "Total Revenue");
                    System.out.println("  ------------------------------");
                    summary.forEach((date, rev) -> System.out.printf("  %-16s Rs %-11.2f%n", date, rev));
                    System.out.println("  ------------------------------");
                    break;

                case 3:
                    List<Map<String, Object>> popular = reportService.getPopularItems();
                    if (popular.isEmpty()) {
                        System.out.println("  [INFO] No sales data to calculate popularity.");
                        return;
                    }

                    System.out.println("\n  === TOP SELLING FOOD ITEMS ===");
                    System.out.printf("  %-4s %-22s %-12s%n", "Rank", "Item Name", "Total Sold");
                    System.out.println("  ----------------------------------------");
                    int rank = 1;
                    for (Map<String, Object> p : popular) {
                        System.out.printf("  #%-3d %-22s %-12s units%n",
                                rank++, p.get("item_name"), p.get("total_qty"));
                    }
                    System.out.println("  ----------------------------------------");
                    break;

                case 4:
                    int completed = reportService.getTotalCompletedOrders();
                    double revenue = reportService.getTotalRevenue();
                    System.out.println();
                    System.out.println("  ----------------------------------------");
                    System.out.println("         OVERALL REVENUE SUMMARY          ");
                    System.out.println("  ----------------------------------------");
                    System.out.printf("  Total Completed Orders : %d%n", completed);
                    System.out.printf("  Total Lifetime Revenue : Rs %.2f%n", revenue);
                    System.out.println("  ----------------------------------------");
                    break;

                case 5:
                    List<Map<String, Object>> salesForExport = reportService.getDailySalesReport(LocalDate.now());
                    if (salesForExport.isEmpty()) {
                        // Use popular items as sample data if daily sales empty
                        salesForExport = reportService.getPopularItems();
                    }
                    String fileName = "sales_report_" + LocalDate.now() + ".csv";
                    try {
                        ReportExporter.exportSalesReport(salesForExport, fileName);
                        System.out.println("  [SUCCESS] Sales report exported to: reports/" + fileName);
                    } catch (IOException e) {
                        System.out.println("  [ERROR] File export error: " + e.getMessage());
                    }
                    break;

                case 6:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid choice.");
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 7. FOOD WASTAGE MANAGEMENT (File I/O)
    // =========================================================================
    private void foodWastageManagement() {
        System.out.println();
        System.out.println("--- FOOD WASTAGE MANAGEMENT ---");
        System.out.println("  1. Record Leftover / Wasted Food");
        System.out.println("  2. View All Wastage Records");
        System.out.println("  3. View Total Wastage Quantity");
        System.out.println("  4. Export Wastage Report to File");
        System.out.println("  5. Back");
        System.out.print("  Enter choice: ");

        int choice = InputValidator.readIntChoice(scanner);

        try {
            switch (choice) {
                case 1:
                    System.out.print("  Food Item Name: ");
                    String foodName = scanner.nextLine().trim();
                    System.out.print("  Quantity Wasted (units/portions): ");
                    int qty = InputValidator.readIntChoice(scanner);
                    System.out.print("  Reason (e.g. Expired, Overcooked, Leftover end of day): ");
                    String reason = scanner.nextLine().trim();

                    if (!InputValidator.isNonEmpty(foodName) || qty <= 0 || !InputValidator.isNonEmpty(reason)) {
                        System.out.println("  [ERROR] All fields required and quantity must be positive.");
                        return;
                    }

                    wastageService.recordWastage(foodName, qty, reason);
                    System.out.println("  [SUCCESS] Wastage entry saved.");
                    break;

                case 2:
                    List<WastageRecord> records = wastageService.getAllWastageRecords();
                    if (records.isEmpty()) {
                        System.out.println("  [INFO] No food wastage recorded. Great job minimizing waste!");
                        return;
                    }

                    System.out.println("\n  ----------------------------------------------------------------------");
                    System.out.printf("  %-4s %-20s %-8s %-12s %-20s%n", "ID", "Food Item", "Qty", "Date", "Reason");
                    System.out.println("  ----------------------------------------------------------------------");
                    for (WastageRecord wr : records) {
                        System.out.printf("  %-4d %-20s %-8d %-12s %-20s%n",
                                wr.getId(), wr.getFoodItemName(), wr.getQuantity(), wr.getDate(), wr.getReason());
                    }
                    System.out.println("  ----------------------------------------------------------------------");
                    break;

                case 3:
                    int totalWaste = wastageService.getTotalWastage();
                    System.out.println("\n  Total portions / items wasted to date: " + totalWaste);
                    break;

                case 4:
                    List<WastageRecord> wastageList = wastageService.getAllWastageRecords();
                    String wFileName = "wastage_report_" + LocalDate.now() + ".txt";
                    try {
                        ReportExporter.exportWastageReport(wastageList, wFileName);
                        System.out.println("  [SUCCESS] Wastage report exported to: reports/" + wFileName);
                    } catch (IOException e) {
                        System.out.println("  [ERROR] File export error: " + e.getMessage());
                    }
                    break;

                case 5:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid choice.");
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }
}
