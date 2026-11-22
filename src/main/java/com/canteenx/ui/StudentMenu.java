package com.canteenx.ui;

import com.canteenx.database.CanteenDataManager;
import com.canteenx.exceptions.InsufficientStockException;
import com.canteenx.exceptions.InvalidOrderException;
import com.canteenx.model.FoodItem;
import com.canteenx.model.Order;
import com.canteenx.model.OrderItem;
import com.canteenx.model.Student;
import com.canteenx.util.InputValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

/**
 * Student Dashboard Menu.
 * Demonstrates:
 * - ArrayList for cart items
 * - Comparable & Comparator for sorting menu
 * - Iterator for traversing order history
 * - Custom Exceptions handling (InsufficientStockException, InvalidOrderException)
 */
public class StudentMenu {

    private final Scanner scanner;
    private final Student student;
    private final CanteenDataManager dataManager;

    public StudentMenu(Scanner scanner, Student student) {
        this.scanner = scanner;
        this.student = student;
        this.dataManager = CanteenDataManager.getInstance();
    }

    public void display() {
        boolean active = true;

        while (active) {
            System.out.println();
            System.out.println("========================================");
            System.out.println("           STUDENT DASHBOARD            ");
            System.out.println("  Welcome, " + student.getName() + " (" + student.getStudentId() + ")");
            System.out.println("========================================");
            System.out.println("  1. View Food Menu");
            System.out.println("  2. Search Food Items");
            System.out.println("  3. Place an Order");
            System.out.println("  4. Track Order by Token");
            System.out.println("  5. View Order History");
            System.out.println("  6. Logout");
            System.out.println();
            System.out.print("  Enter choice (1-6): ");

            int choice = InputValidator.readIntChoice(scanner);

            switch (choice) {
                case 1:
                    viewMenu();
                    break;
                case 2:
                    searchMenu();
                    break;
                case 3:
                    placeOrder();
                    break;
                case 4:
                    trackOrder();
                    break;
                case 5:
                    viewOrderHistory();
                    break;
                case 6:
                    System.out.println("\n  Logged out successfully. See you again!");
                    active = false;
                    break;
                default:
                    System.out.println("\n  [ERROR] Please enter a valid number (1-6).");
            }
        }
    }

    private void viewMenu() {
        List<FoodItem> items = dataManager.getAvailableFoodItems();
        System.out.println("\n=================== CANTEEN MENU ===================");
        printTable(items);
    }

    private void searchMenu() {
        System.out.println("\n--- Search & Filter Menu ---");
        System.out.println("  1. Search by Food Name");
        System.out.println("  2. Sort by Price (Low to High)");
        System.out.println("  3. Sort by Price (High to Low)");
        System.out.print("  Enter option: ");

        int opt = InputValidator.readIntChoice(scanner);
        List<FoodItem> items = dataManager.getAvailableFoodItems();

        if (opt == 1) {
            System.out.print("  Enter name keyword (e.g. Dosa, Chai, Burger): ");
            String kw = scanner.nextLine().trim().toLowerCase();
            List<FoodItem> found = new ArrayList<>();
            for (FoodItem item : items) {
                if (item.getName().toLowerCase().contains(kw)) {
                    found.add(item);
                }
            }
            if (found.isEmpty()) {
                System.out.println("  [INFO] No food items found matching: " + kw);
            } else {
                printTable(found);
            }
        } else if (opt == 2) {
            // Sort Low to High using natural Comparable<FoodItem>
            Collections.sort(items);
            System.out.println("\n--- Sorted by Price (Low to High) ---");
            printTable(items);
        } else if (opt == 3) {
            // Sort High to Low using Comparator
            items.sort(Comparator.comparingDouble(FoodItem::getPrice).reversed());
            System.out.println("\n--- Sorted by Price (High to Low) ---");
            printTable(items);
        }
    }

    private void placeOrder() {
        List<FoodItem> available = dataManager.getAvailableFoodItems();
        if (available.isEmpty()) {
            System.out.println("\n  [INFO] No food items available right now.");
            return;
        }

        System.out.println("\n================= AVAILABLE FOOD ITEMS =================");
        printTable(available);

        List<OrderItem> cart = new ArrayList<>();
        boolean adding = true;

        while (adding) {
            System.out.print("\n  Enter Food Item ID (or 0 to checkout): ");
            int foodId = InputValidator.readIntChoice(scanner);

            if (foodId == 0) {
                if (cart.isEmpty()) {
                    System.out.println("  Cart is empty. Order cancelled.");
                    return;
                }
                break;
            }

            FoodItem food = dataManager.getFoodItemById(foodId);
            if (food == null || !food.isAvailable()) {
                System.out.println("  [ERROR] Invalid food ID. Please select from the table above.");
                continue;
            }

            System.out.print("  Enter Quantity for " + food.getName() + " (In Stock: " + food.getStock() + "): ");
            int qty = InputValidator.readIntChoice(scanner);

            if (qty <= 0) {
                System.out.println("  [ERROR] Quantity must be at least 1.");
                continue;
            }

            if (qty > food.getStock()) {
                System.out.println("  [ERROR] Only " + food.getStock() + " available in stock.");
                continue;
            }

            // Check if already in cart
            boolean exists = false;
            for (OrderItem oi : cart) {
                if (oi.getFoodItemId() == foodId) {
                    oi.setQuantity(oi.getQuantity() + qty);
                    oi.setSubtotal(oi.getQuantity() * oi.getPrice());
                    exists = true;
                    System.out.println("  Updated quantity in cart (" + oi.getQuantity() + " total).");
                    break;
                }
            }

            if (!exists) {
                OrderItem oi = new OrderItem(0, 0, food.getId(), food.getName(), qty, food.getPrice());
                cart.add(oi);
                System.out.println("  Added " + food.getName() + " x" + qty + " to cart.");
            }

            System.out.print("  Add another item? (y/n): ");
            String ans = scanner.nextLine().trim();
            if (!ans.equalsIgnoreCase("y") && !ans.equalsIgnoreCase("yes")) {
                adding = false;
            }
        }

        // Show Cart Summary
        System.out.println("\n==================== YOUR CART ====================");
        double total = 0.0;
        int num = 1;
        for (OrderItem oi : cart) {
            System.out.printf("  %d. %-22s x %-2d  Rs %-7.2f = Rs %.2f%n",
                    num++, oi.getFoodItemName(), oi.getQuantity(), oi.getPrice(), oi.getSubtotal());
            total += oi.getSubtotal();
        }
        System.out.println("---------------------------------------------------");
        System.out.printf("  TOTAL PAYABLE: Rs %.2f%n", total);
        System.out.println("===================================================");

        System.out.print("  Confirm and generate order token? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("y") && !confirm.equalsIgnoreCase("yes")) {
            System.out.println("  [INFO] Order discarded.");
            return;
        }

        try {
            Order order = dataManager.placeOrder(student.getId(), student.getName(), cart);
            System.out.println("\n========================================");
            System.out.println("       ORDER PLACED SUCCESSFULLY!       ");
            System.out.println("========================================");
            System.out.println("  >>> YOUR ORDER TOKEN: " + order.getOrderToken() + " <<<");
            System.out.printf("  Total Amount : Rs %.2f%n", order.getTotalAmount());
            System.out.printf("  Order Status : %s%n", order.getStatus());
            System.out.println("  Please collect your meal when token is called!");
            System.out.println("========================================");
        } catch (InsufficientStockException | InvalidOrderException e) {
            System.out.println("\n  [ORDER FAILED] " + e.getMessage());
        }
    }

    private void trackOrder() {
        System.out.print("\n  Enter your Order Token (e.g. CX-12345): ");
        String token = scanner.nextLine().trim();

        Order order = dataManager.getOrderByToken(token);
        if (order == null) {
            System.out.println("  [ERROR] No order found with token: " + token);
            return;
        }

        System.out.println("\n----------------- ORDER DETAILS -----------------");
        System.out.println("  Token        : " + order.getOrderToken());
        System.out.println("  Student Name : " + order.getStudentName());
        System.out.println("  Status       : " + order.getStatus());
        System.out.printf("  Total Amount : Rs %.2f%n", order.getTotalAmount());
        System.out.println("  Items:");
        for (OrderItem oi : order.getItems()) {
            System.out.printf("    - %-20s x %d (Rs %.2f)%n", oi.getFoodItemName(), oi.getQuantity(), oi.getSubtotal());
        }
        System.out.println("-------------------------------------------------");
    }

    private void viewOrderHistory() {
        List<Order> history = dataManager.getOrdersByStudent(student.getId());
        if (history.isEmpty()) {
            System.out.println("\n  [INFO] You haven't placed any orders yet.");
            return;
        }

        System.out.println("\n================= YOUR ORDER HISTORY =================");
        // Demonstrating Iterator (Lec 6-7)
        Iterator<Order> it = history.iterator();
        int count = 1;
        while (it.hasNext()) {
            Order o = it.next();
            System.out.printf("  [%d] Token: %-10s | Rs %-7.2f | Status: %s%n",
                    count++, o.getOrderToken(), o.getTotalAmount(), o.getStatus());
        }
        System.out.println("======================================================");
    }

    private void printTable(List<FoodItem> items) {
        System.out.printf("  %-4s %-22s %-12s %-10s %-8s%n", "ID", "Name", "Category", "Price", "Stock");
        System.out.println("  ------------------------------------------------------------");
        for (FoodItem item : items) {
            System.out.printf("  %-4d %-22s %-12s Rs %-7.2f %-8d%n",
                    item.getId(),
                    item.getName(),
                    item.getCategoryName() != null ? item.getCategoryName() : "General",
                    item.getPrice(),
                    item.getStock());
        }
        System.out.println("  ------------------------------------------------------------");
    }
}
