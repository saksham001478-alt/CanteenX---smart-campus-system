package com.canteenx.ui;

import com.canteenx.exceptions.FoodNotFoundException;
import com.canteenx.exceptions.InsufficientStockException;
import com.canteenx.exceptions.InvalidOrderException;
import com.canteenx.model.Category;
import com.canteenx.model.FoodItem;
import com.canteenx.model.Order;
import com.canteenx.model.OrderItem;
import com.canteenx.model.Student;
import com.canteenx.service.FoodService;
import com.canteenx.service.OrderService;
import com.canteenx.util.GenericRepository;
import com.canteenx.util.InputValidator;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

/**
 * Terminal UI menu for logged-in students.
 * Provides menu browsing, food searching, cart-based ordering,
 * token tracking, and order history viewing.
 * Demonstrates Collections (ArrayList, Iterator), Generics (GenericRepository),
 * and Stream API / Lambdas.
 */
public class StudentMenu {

    private final Scanner scanner;
    private final Student student;
    private final FoodService foodService;
    private final OrderService orderService;

    public StudentMenu(Scanner scanner, Student student) {
        this.scanner = scanner;
        this.student = student;
        this.foodService = new FoodService();
        this.orderService = new OrderService();
    }

    /**
     * Main display loop for student operations.
     */
    public void display() {
        boolean active = true;

        while (active) {
            printStudentHeader();
            System.out.println("  1. View Food Menu");
            System.out.println("  2. Search & Filter Food");
            System.out.println("  3. Place Order");
            System.out.println("  4. Track Order");
            System.out.println("  5. Order History");
            System.out.println("  6. Logout");
            System.out.println();
            System.out.print("  Enter your choice: ");

            int choice = InputValidator.readIntChoice(scanner);

            switch (choice) {
                case 1:
                    viewFoodMenu();
                    break;
                case 2:
                    searchFoodMenu();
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
                    System.out.println("\n  Logging out... See you soon, " + student.getName() + "!");
                    active = false;
                    break;
                default:
                    System.out.println("\n  [ERROR] Invalid choice. Please enter 1-6.");
            }
        }
    }

    private void printStudentHeader() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("           STUDENT DASHBOARD            ");
        System.out.println("  Welcome, " + student.getName() + " (" + student.getStudentId() + ")");
        System.out.println("========================================");
        System.out.println();
    }

    /**
     * Displays all available food items organized in a clean table.
     */
    private void viewFoodMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             FOOD MENU                  ");
        System.out.println("========================================");

        try {
            List<FoodItem> items = foodService.getAvailableFoodItems();
            if (items.isEmpty()) {
                System.out.println("  [INFO] No food items currently available.");
                return;
            }

            displayFoodTable(items);
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error fetching menu: " + e.getMessage());
        }
    }

    /**
     * Submenu for searching, filtering, and sorting food items.
     * Demonstrates GenericRepository and Stream/Lambda usage.
     */
    private void searchFoodMenu() {
        try {
            List<FoodItem> allAvailable = foodService.getAvailableFoodItems();
            if (allAvailable.isEmpty()) {
                System.out.println("  [INFO] No food items available to search.");
                return;
            }

            // Using GenericRepository to manage and query food items
            GenericRepository<FoodItem> repo = new GenericRepository<>(allAvailable);

            System.out.println();
            System.out.println("--- Search & Filter Options ---");
            System.out.println("  1. Search by Food Name");
            System.out.println("  2. Filter by Category");
            System.out.println("  3. Sort by Price (Low to High)");
            System.out.println("  4. Sort by Price (High to Low)");
            System.out.println("  5. Back");
            System.out.print("  Enter choice: ");

            int subChoice = InputValidator.readIntChoice(scanner);

            switch (subChoice) {
                case 1:
                    System.out.print("  Enter keyword to search: ");
                    String keyword = scanner.nextLine().trim();
                    if (!InputValidator.isNonEmpty(keyword)) {
                        System.out.println("  [ERROR] Keyword cannot be empty.");
                        return;
                    }
                    // Filter using GenericRepository with Lambda Predicate
                    List<FoodItem> searchResults = repo.filter(
                            item -> item.getName().toLowerCase().contains(keyword.toLowerCase())
                    );
                    if (searchResults.isEmpty()) {
                        System.out.println("  [INFO] No matching items found for: " + keyword);
                    } else {
                        System.out.println("\n  Found " + searchResults.size() + " matching item(s):");
                        displayFoodTable(searchResults);
                    }
                    break;

                case 2:
                    List<Category> categories = foodService.getAllCategories();
                    System.out.println("\n  Available Categories:");
                    for (Category cat : categories) {
                        System.out.printf("  [%d] %s%n", cat.getId(), cat.getName());
                    }
                    System.out.print("  Enter Category ID: ");
                    int catId = InputValidator.readIntChoice(scanner);
                    List<FoodItem> catItems = repo.filter(item -> item.getCategoryId() == catId);
                    if (catItems.isEmpty()) {
                        System.out.println("  [INFO] No items found in this category.");
                    } else {
                        displayFoodTable(catItems);
                    }
                    break;

                case 3:
                    // Sort Low to High using GenericRepository and Comparator
                    List<FoodItem> lowToHigh = repo.sort(Comparator.comparingDouble(FoodItem::getPrice));
                    System.out.println("\n  Menu Sorted by Price (Low to High):");
                    displayFoodTable(lowToHigh);
                    break;

                case 4:
                    // Sort High to Low using reversed comparator
                    List<FoodItem> highToLow = repo.sort(Comparator.comparingDouble(FoodItem::getPrice).reversed());
                    System.out.println("\n  Menu Sorted by Price (High to Low):");
                    displayFoodTable(highToLow);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("  [ERROR] Invalid option.");
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        }
    }

    /**
     * Handles food item selection, cart management, inventory verification,
     * and order confirmation with unique token generation.
     */
    private void placeOrder() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             PLACE AN ORDER             ");
        System.out.println("========================================");

        try {
            List<FoodItem> availableItems = foodService.getAvailableFoodItems();
            if (availableItems.isEmpty()) {
                System.out.println("  [INFO] Canteen menu is currently empty.");
                return;
            }

            displayFoodTable(availableItems);

            // ArrayList used for dynamic cart items
            List<OrderItem> cart = new ArrayList<>();
            boolean addingItems = true;

            while (addingItems) {
                System.out.println();
                System.out.print("  Enter Food Item ID to add (or 0 to finish): ");
                int foodId = InputValidator.readIntChoice(scanner);

                if (foodId == 0) {
                    if (cart.isEmpty()) {
                        System.out.println("  Cart is empty. Order cancelled.");
                        return;
                    }
                    addingItems = false;
                    break;
                }

                // Verify food item exists
                FoodItem selectedItem = null;
                for (FoodItem item : availableItems) {
                    if (item.getId() == foodId) {
                        selectedItem = item;
                        break;
                    }
                }

                if (selectedItem == null) {
                    System.out.println("  [ERROR] Invalid Food Item ID. Please choose from the list.");
                    continue;
                }

                System.out.print("  Enter Quantity for " + selectedItem.getName() + ": ");
                int qty = InputValidator.readIntChoice(scanner);
                if (qty <= 0) {
                    System.out.println("  [ERROR] Quantity must be greater than 0.");
                    continue;
                }

                // Check if already in cart - if so, update quantity
                boolean alreadyInCart = false;
                for (OrderItem existingItem : cart) {
                    if (existingItem.getFoodItemId() == foodId) {
                        existingItem.setQuantity(existingItem.getQuantity() + qty);
                        existingItem.setSubtotal(existingItem.getQuantity() * existingItem.getPrice());
                        alreadyInCart = true;
                        System.out.println("  Updated quantity in cart (" + existingItem.getQuantity() + " total).");
                        break;
                    }
                }

                if (!alreadyInCart) {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setFoodItemId(selectedItem.getId());
                    orderItem.setFoodItemName(selectedItem.getName());
                    orderItem.setQuantity(qty);
                    orderItem.setPrice(selectedItem.getPrice());
                    orderItem.setSubtotal(qty * selectedItem.getPrice());
                    cart.add(orderItem);
                    System.out.println("  Added " + selectedItem.getName() + " x" + qty + " to cart.");
                }

                System.out.print("  Add another item? (y/n): ");
                String more = scanner.nextLine().trim();
                if (!more.equalsIgnoreCase("y") && !more.equalsIgnoreCase("yes")) {
                    addingItems = false;
                }
            }

            // Display Cart Summary
            System.out.println();
            System.out.println("========================================");
            System.out.println("             CART SUMMARY               ");
            System.out.println("========================================");
            System.out.printf("  %-4s %-20s %-5s %-10s %-10s%n", "No", "Item", "Qty", "Price", "Subtotal");
            System.out.println("  --------------------------------------------------");

            double total = 0.0;
            int itemIndex = 1;
            for (OrderItem oi : cart) {
                System.out.printf("  %-4d %-20s %-5d Rs %-7.2f Rs %-8.2f%n",
                        itemIndex++, oi.getFoodItemName(), oi.getQuantity(), oi.getPrice(), oi.getSubtotal());
                total += oi.getSubtotal();
            }
            System.out.println("  --------------------------------------------------");
            System.out.printf("  TOTAL AMOUNT PAYABLE: Rs %.2f%n", total);
            System.out.println("========================================");

            System.out.print("  Confirm order and generate token? (y/n): ");
            String confirm = scanner.nextLine().trim();
            if (!confirm.equalsIgnoreCase("y") && !confirm.equalsIgnoreCase("yes")) {
                System.out.println("  [INFO] Order discarded by user.");
                return;
            }

            // Place order through OrderService (handles stock deduction and atomic transaction)
            Order confirmedOrder = orderService.placeOrder(student.getId(), cart);

            System.out.println();
            System.out.println("========================================");
            System.out.println("        ORDER PLACED SUCCESSFULLY!      ");
            System.out.println("========================================");
            System.out.println("  >>> YOUR ORDER TOKEN: " + confirmedOrder.getOrderToken() + " <<<");
            System.out.printf("  Order ID    : %d%n", confirmedOrder.getId());
            System.out.printf("  Total Amount: Rs %.2f%n", confirmedOrder.getTotalAmount());
            System.out.printf("  Status      : %s%n", confirmedOrder.getStatus());
            System.out.println("  Please show this token at the counter to collect your food.");
            System.out.println("========================================");

        } catch (InsufficientStockException e) {
            System.out.println("\n  [ORDER REJECTED] " + e.getMessage());
        } catch (InvalidOrderException e) {
            System.out.println("\n  [INVALID ORDER] " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("\n  [DATABASE ERROR] Could not place order: " + e.getMessage());
        }
    }

    /**
     * Tracks an order using order token or order ID.
     */
    private void trackOrder() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             TRACK ORDER                ");
        System.out.println("========================================");
        System.out.print("  Enter Order Token (e.g. CX-12345): ");
        String token = scanner.nextLine().trim();

        if (!InputValidator.isNonEmpty(token)) {
            System.out.println("  [ERROR] Token cannot be empty.");
            return;
        }

        try {
            Order order = orderService.getOrderByToken(token);
            if (order == null) {
                System.out.println("  [ERROR] No order found with token: " + token);
                return;
            }

            displayOrderDetails(order);
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        }
    }

    /**
     * Views past orders for the logged-in student.
     * Demonstrates Iterator usage for traversing the collection.
     */
    private void viewOrderHistory() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             ORDER HISTORY              ");
        System.out.println("========================================");

        try {
            List<Order> orders = orderService.getStudentOrders(student.getId());

            if (orders == null || orders.isEmpty()) {
                System.out.println("  [INFO] You have not placed any orders yet.");
                return;
            }

            System.out.println("  Total orders found: " + orders.size());
            System.out.println();

            // Demonstrating Iterator traversal
            Iterator<Order> iterator = orders.iterator();
            int count = 1;
            while (iterator.hasNext()) {
                Order ord = iterator.next();
                System.out.printf("  [%d] Token: %-12s | Date: %-16s | Rs %-8.2f | Status: %s%n",
                        count++,
                        ord.getOrderToken(),
                        ord.getOrderDate() != null ? ord.getOrderDate().toString().substring(0, 16) : "N/A",
                        ord.getTotalAmount(),
                        ord.getStatus());
            }

            System.out.println();
            System.out.print("  Enter order number to view full details (or 0 to return): ");
            int orderChoice = InputValidator.readIntChoice(scanner);

            if (orderChoice > 0 && orderChoice <= orders.size()) {
                Order selected = orders.get(orderChoice - 1);
                // Fetch full order with items if needed
                Order fullOrder = orderService.getOrderById(selected.getId());
                displayOrderDetails(fullOrder != null ? fullOrder : selected);
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database error: " + e.getMessage());
        }
    }

    private void displayFoodTable(List<FoodItem> items) {
        System.out.println("  ------------------------------------------------------------------");
        System.out.printf("  %-4s %-22s %-16s %-10s %-10s%n", "ID", "Name", "Category", "Price", "Status");
        System.out.println("  ------------------------------------------------------------------");
        for (FoodItem item : items) {
            System.out.printf("  %-4d %-22s %-16s Rs %-7.2f %-10s%n",
                    item.getId(),
                    item.getName(),
                    item.getCategoryName() != null ? item.getCategoryName() : "General",
                    item.getPrice(),
                    item.isAvailable() ? "Available" : "Sold Out");
        }
        System.out.println("  ------------------------------------------------------------------");
    }

    private void displayOrderDetails(Order order) {
        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println("           ORDER DETAILS                ");
        System.out.println("----------------------------------------");
        System.out.println("  Order ID     : " + order.getId());
        System.out.println("  Token        : " + order.getOrderToken());
        System.out.println("  Status       : " + order.getStatus());
        System.out.println("  Date & Time  : " + (order.getOrderDate() != null ? order.getOrderDate().toString() : "N/A"));
        System.out.println("  Items ordered:");

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                System.out.printf("    - %-20s x %d (Rs %.2f each) = Rs %.2f%n",
                        item.getFoodItemName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getSubtotal());
            }
        } else {
            System.out.println("    (No individual item records available)");
        }
        System.out.printf("  Total Amount : Rs %.2f%n", order.getTotalAmount());
        System.out.println("----------------------------------------");
    }
}
