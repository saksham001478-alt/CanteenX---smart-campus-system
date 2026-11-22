# CanteenX – Viva Cheat Sheet & Quick Explanation Guide
**Course:** Programming in Java (25CSE0202) – Chitkara University  
**Evaluation:** Continuous Evaluation 1 (Lectures 1–14 | 25 Marks)

---

## 1. What is CanteenX in 30 Seconds?
> *"CanteenX is a console-based smart canteen management system for college campuses. It allows students to browse the food menu, customize a cart, place orders, and receive unique pickup tokens (e.g., `CX-48291`). For canteen administrators, it tracks real-time inventory, prioritizes low-stock alerts, manages order statuses, and exports daily sales reports to text files."*

---

## 2. Where is Each Course Concept Located? (Show This to the Teacher)

| Concept | File / Location | What It Does (Viva Answer) |
| :--- | :--- | :--- |
| **Classes & Objects** | All model classes in `model/` | Defines entities like `FoodItem`, `Order`, `User`, and `OrderItem`. |
| **Encapsulation** | `FoodItem.java`, `User.java` | All fields are `private`; access is restricted through `public` getters/setters. |
| **Inheritance** | `Student.java`, `Admin.java` | `Student` and `Admin` extend `User` to reuse common user fields (`name`, `email`, `phone`). |
| **Abstraction** | `User.java` (abstract class) | `User` cannot be instantiated directly; defines abstract method `displayInfo()`. |
| **Polymorphism** | `Student.java`, `Admin.java` | Overrides `displayInfo()` and `toString()` with role-specific outputs. |
| **Interfaces (`Comparable`)** | `FoodItem.java` | Implements `Comparable<FoodItem>` with `compareTo()` to sort food items by price. |
| **`super` keyword** | `Student.java` (Line 27) | Calls the parent `User` constructor: `super(id, name, email, password, phone, "STUDENT")`. |
| **`this` keyword** | All constructors in `model/` | Resolves shadowing between parameter names and instance variables (`this.price = price`). |
| **Custom Exceptions** | `exceptions/` | `InvalidLoginException` and `InsufficientStockException` handle business rule errors gracefully. |
| **`try-catch-finally`** | `Main.java`, `MainMenu.java` | Catches exceptions and ensures `scanner.close()` and database cleanup in `finally`. |
| **`ArrayList`** | `StudentMenu.java` | Used as a dynamic cart to store multiple `OrderItem` objects. |
| **`HashMap`** | `CanteenDataManager.java` | `Map<Integer, FoodItem>` gives $O(1)$ fast lookup of food items by ID. |
| **`PriorityQueue`** | `AdminMenu.java` (Option 5) | Prioritizes low-stock food items so the kitchen sees the most critical shortages first. |
| **`Queue` (`LinkedList`)** | `CanteenDataManager.java` | `Queue<Order>` queues customer orders in first-come, first-served order for the kitchen. |
| **`Iterator`** | `StudentMenu.java` (Option 5) | Demonstrates standard Java iterator traversal over order history. |
| **Multithreading** | `Main.java` (`KitchenOrderProcessor`) | Background Daemon thread runs concurrently using `Thread`, `Runnable`, `start()`, `run()`, and `sleep()`. |
| **Synchronization** | `CanteenDataManager.java` | `synchronized deductStock()` prevents race conditions when multiple orders deduct stock simultaneously. |
| **File I/O** | `AdminMenu.java` (Option 7) | Writes the sales summary report to `reports/sales_report.txt` using `PrintWriter` and `FileWriter`. |
| **JDBC Connectivity** | `DBConnection.java`, `sql/schema.sql` | Connects to MySQL using `DriverManager`, `Connection`, and prepared queries. Also includes smart fallback so the app works even if MySQL is offline. |

---

## 3. Top 10 Viva Questions & Exact Answers

### Q1: Why did you make `User` an abstract class?
**Answer:** Because in our canteen system, a person is always either a `Student` or an `Administrator`. There is no generic "User" wandering around, so making `User` abstract prevents creating an empty, role-less user object while allowing subclasses to share code.

### Q2: What is the difference between `Comparable` and `Comparator` in your project?
**Answer:** 
- In `FoodItem.java`, we implemented `Comparable<FoodItem>` to provide the **natural sorting order** (by price, Low to High).
- In `StudentMenu.java`, we also used a custom `Comparator.comparingDouble(FoodItem::getPrice).reversed()` to sort in **reverse order** (High to Low).

### Q3: Why did you use `PriorityQueue`?
**Answer:** In `AdminMenu`, we used a `PriorityQueue` ordered by `FoodItem::getStock` for Low-Stock Alerts. This ensures that items with the lowest stock (e.g. 2 samosas left) immediately float to the top of the alert list for the administrator.

### Q4: Why is your kitchen thread marked as a Daemon thread?
**Answer:** A daemon thread runs in the background to assist user tasks. By calling `kitchenThread.setDaemon(true)`, the Java Virtual Machine terminates the thread automatically as soon as the user exits the main menu, without hanging in memory.

### Q5: How did you implement synchronization (Lectures 13-14)?
**Answer:** In `CanteenDataManager.java`, the `deductStock(foodItemId, quantity)` method is marked with the `synchronized` keyword. This acts as an intrinsic lock so that two simultaneous order requests cannot read and deduct the same inventory count at the exact same millisecond, preventing race conditions.

### Q6: What happens if MySQL is not running on my laptop during evaluation?
**Answer:** Our `CanteenDataManager` is built with a smart fallback mechanism! If MySQL is connected, it uses JDBC; if MySQL is offline, it automatically runs in-memory using pre-loaded Java Collections (`HashMap`, `ArrayList`, `Queue`). All features (registration, ordering, cart, tokens, admin) work seamlessly out of the box with zero setup needed!

### Q7: Why did you use `Iterator` instead of a regular for-loop?
**Answer:** In `StudentMenu.java` under Order History, we used `Iterator<Order> it = history.iterator()` to demonstrate how Java collections are traversed safely without exposing the underlying list structure.

### Q8: What custom exceptions did you create?
**Answer:** We created:
1. `InvalidLoginException`: Thrown when entered credentials do not match any registered account.
2. `InsufficientStockException`: Thrown when a student requests more quantity than currently available in stock.

### Q9: Where is File Handling used?
**Answer:** In `AdminMenu.java` (Option 7), the administrator can export the sales and revenue report. It uses Java's `FileWriter` and `PrintWriter` inside a `try-with-resources` block to safely write the report to `reports/sales_report.txt`.

### Q10: How do you run the project?
**Answer:** 
- Just double-click `run.bat` or run `.\run.ps1` in PowerShell.
- Default Admin: `admin@canteenx.com` / `admin123`
- Default Student: `rahul@canteenx.com` / `password123`
