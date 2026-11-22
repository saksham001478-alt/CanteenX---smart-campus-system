# CanteenX – Smart Campus Canteen Ordering and Inventory Management System

**Course:** Programming in Java (25CSE0202)  
**Institution:** Chitkara University  
**Evaluation:** Continuous Evaluation 1 (Lectures 1–14 | Total: 25 Marks)  
**Technology Stack:** Java (JDK 17+), MySQL, JDBC, Scanner Console Interface, Maven

---

## 1. Problem Statement (Evaluation Component 1: 3 Marks)

College cafeterias during peak break hours experience severe physical congestion, long waiting lines at billing counters, verbal miscommunications in food preparation, and lack of real-time inventory visibility. Canteen staff frequently face either food stockouts or significant food wastage due to manual record-keeping, while students lose valuable break time waiting in disorganised queues.

**CanteenX** is designed as a focused, menu-driven, console-based Java application to resolve these operational bottlenecks by providing:
1. **Self-Service Order Placement:** Students browse categorized food items, build dynamic carts, and obtain unique order tokens (`CX-xxxxx`).
2. **Real-Time Inventory Synchronization:** Atomic stock deduction at order confirmation to prevent overselling, coupled with priority low-stock alerts.
3. **Food Wastage Tracking:** Daily tracking of unsold/spoilage food with analytical logs to support sustainable campus dining.
4. **Sales Analytics:** Automated reporting of daily revenue and top-selling food items with CSV/text file exports.

---

## 2. Project Objectives & Scope (Evaluation Component 2: 2 Marks)

### Project Objectives
- Automate food ordering workflows using role-based access control (Student vs. Administrator).
- Maintain data consistency across orders, order items, and inventory using JDBC transactions.
- Implement thread safety and background daemon monitoring without overcomplicating concurrency.
- Demonstrate comprehensive Java OOP, Collections, Custom Exception Handling, Streams/Lambdas, Generics, and File I/O.

### Project Boundaries & Scope
- **Student Scope:**
  - Secure account registration & SHA-256 hashed password authentication.
  - Browse food categories and available items.
  - Search items by keyword, filter by category, and sort by price.
  - Multi-item cart placement with real-time inventory verification and token generation.
  - Live status tracking (`PLACED`, `PREPARING`, `READY`, `COMPLETED`, `CANCELLED`).
  - Historical order inspection.
- **Administrator Scope:**
  - Executive dashboard displaying total orders, revenue, inventory alerts, and pending orders.
  - Category management (CRUD operations with soft-delete support).
  - Food menu management (pricing, descriptions, availability toggles).
  - Inventory management (stock replenishment, absolute overrides, priority low-stock warnings).
  - Order lifecycle processing and order cancellation with automatic stock restoration.
  - Sales reporting (daily sales, revenue summaries, top-selling foods) with CSV file export.
  - Food wastage logging and export.

---

## 3. Project Architecture & Design (Evaluation Component 3: 9 Marks)

### Package Hierarchy
```
f:/Canteenx/
├── pom.xml
├── README.md
├── lib/
│   └── mysql-connector-j-8.0.33.jar
├── reports/
│   ├── activity.log
│   ├── sales_report_YYYY-MM-DD.csv
│   └── wastage_report_YYYY-MM-DD.txt
├── sql/
│   ├── schema.sql
│   └── sample_data.sql
└── src/
    └── main/
        ├── resources/
        │   └── db.properties
        └── java/
            └── com/
                └── canteenx/
                    ├── Main.java
                    ├── database/
                    │   └── DBConnection.java
                    ├── model/
                    │   ├── User.java              (Abstract Base Class)
                    │   ├── Student.java           (Extends User)
                    │   ├── Admin.java             (Extends User)
                    │   ├── Category.java          (Implements Comparable<Category>)
                    │   ├── FoodItem.java          (Implements Comparable<FoodItem>)
                    │   ├── Inventory.java
                    │   ├── Order.java
                    │   ├── OrderItem.java
                    │   └── WastageRecord.java
                    ├── dao/
                    │   ├── UserDAO.java
                    │   ├── CategoryDAO.java
                    │   ├── FoodDAO.java
                    │   ├── InventoryDAO.java
                    │   ├── OrderDAO.java
                    │   └── WastageDAO.java
                    ├── service/
                    │   ├── AuthenticationService.java
                    │   ├── FoodService.java
                    │   ├── InventoryService.java
                    │   ├── OrderService.java
                    │   ├── ReportService.java
                    │   └── WastageService.java
                    ├── exceptions/
                    │   ├── InvalidLoginException.java
                    │   ├── InsufficientStockException.java
                    │   ├── InvalidOrderException.java
                    │   └── FoodNotFoundException.java
                    ├── util/
                    │   ├── InputValidator.java    (Static validation utility)
                    │   ├── ReportExporter.java    (File I/O utility)
                    │   └── GenericRepository.java (Java Generics & Streams)
                    └── ui/
                        ├── MainMenu.java
                        ├── StudentMenu.java
                        └── AdminMenu.java
```

### Relational Data Model (MySQL)

```
   +-------------------+        1 : N        +-------------------+
   |       users       |-------------------->|      orders       |
   |-------------------|                     |-------------------|
   | id (PK)           |                     | id (PK)           |
   | student_id UNIQUE |                     | user_id (FK)      |
   | email UNIQUE      |                     | order_token UNIQUE|
   | password (SHA256) |                     | total_amount      |
   | role (STUDENT/ADM)|                     | status            |
   +-------------------+                     +-------------------+
                                                       | 1
                                                       |
                                                       | N
   +-------------------+        1 : N        +-------------------+
   |    categories     |-------------------->|    order_items    |
   |-------------------|                     |-------------------|
   | id (PK)           |                     | id (PK)           |
   | name UNIQUE       |                     | order_id (FK)     |
   | is_active         |                     | food_item_id (FK) |
   +-------------------+                     | quantity, price   |
             | 1                             | subtotal          |
             |                               +-------------------+
             | N                                       |
   +-------------------+                               |
   |    food_items     |<------------------------------+
   |-------------------|        1 : 1        +-------------------+
   | id (PK)           |-------------------->|     inventory     |
   | category_id (FK)  |                     |-------------------|
   | name, price       |                     | id (PK)           |
   | is_available      |                     | food_item_id (FK) |
   +-------------------+                     | current_stock     |
                                             | minimum_stock     |
   +--------------------+                    +-------------------+
   |  wastage_records   |
   |--------------------|
   | id (PK)            |
   | food_item_name     |
   | quantity, date     |
   | reason             |
   +--------------------+
```

---

## 4. Integration of Course Concepts (Evaluation Component 4: 6 Marks)

The project maps to the official Chitkara University **Programming in Java (25CSE0202)** course syllabus (Lectures 1–14):

| Lecture & Topic | Concept Covered | Implementation in CanteenX |
| :--- | :--- | :--- |
| **Lec 1: OOP Foundations** | Classes & Objects, Encapsulation, `this`, `static`, Constructors | All classes in `com.canteenx.model` utilize private fields with getters/setters. Constructor chaining with `this`. `DBConnection` and `InputValidator` demonstrate utility `static` patterns. |
| **Lec 1: Inheritance & Abstraction** | Abstract Classes, `super()`, Method Overriding, Polymorphism | `User` is an `abstract` base class extended by `Student` and `Admin`. Subclasses call `super(...)` and override polymorphic `displayInfo()`. |
| **Lec 1: Interfaces** | `Comparable<T>` interface | `Category` implements `Comparable<Category>` (alphabetical sort). `FoodItem` implements `Comparable<FoodItem>` (price-based natural ordering). |
| **Lec 2: Strings & Wrappers** | String immutability, formatting, regex, Wrapper parsing | `InputValidator` uses regex for email & 10-digit phone validation. `Integer.parseInt` and `Double.parseDouble` safely parse user inputs without throwing unchecked runtime failures. |
| **Lec 3: Exception Handling** | `try-catch-finally`, `throws`, custom exceptions, propagation | Custom checked exceptions in `com.canteenx.exceptions` (`InvalidLoginException`, `InsufficientStockException`, `InvalidOrderException`, `FoodNotFoundException`). Propagated from DAO/Service to UI layers. |
| **Lec 4: Integrated Console Practice** | Robust input handling, validation, test assertions | Safe scanner reading in `InputValidator.readIntChoice()` and `readDouble()`. Trailing newlines consumed properly to prevent UI skipping bugs. |
| **Lec 5: Collections I** | `ArrayList`, `TreeSet`, `LinkedHashSet` | `ArrayList` stores cart items (`List<OrderItem>`). `TreeSet` displays auto-sorted food items in `AdminMenu`. `LinkedHashSet` maintains distinct insertion-ordered category names. |
| **Lec 6-7: Collections II** | `HashMap`, `LinkedHashMap`, `TreeMap`, `PriorityQueue`, `Queue` | `HashMap` stores key-value dashboard metrics. `LinkedHashMap` maintains order history lookup. `TreeMap` sorts daily sales chronologically. `PriorityQueue` sorts critical low-stock items. `LinkedList` acts as a `Queue` for batch inventory processing. |
| **Lec 6-7: Iterators** | `Iterator`, `ListIterator` | `Iterator<Order>` iterates student order history in `StudentMenu`. `ListIterator<Map<String,Object>>` navigates sales rows in `AdminMenu`. |
| **Lec 8: Comparators & Sorting** | `Comparator`, `Collections` utility | `FoodService.sortFoodByPrice()` sorts food items ascending/descending using `Comparator.comparingDouble(FoodItem::getPrice)`. |
| **Lec 9-10: Multithreading** | `Thread`, `Runnable`, `start()`, `run()`, `sleep()`, `interrupt()` | In `Main.java`, a background `Thread` running `OrderStatusMonitor` implements `Runnable`, using `sleep(60000)` and handling `InterruptedException`. |
| **Lec 11-12: Thread Lifecycle & Scheduling** | Daemon threads, priorities, thread states | `orderMonitorThread.setDaemon(true)` and `setPriority(Thread.MIN_PRIORITY)` ensure smooth background execution without blocking the console thread. States: `NEW` -> `RUNNABLE` -> `TIMED_WAITING` -> `TERMINATED`. |
| **Lec 13-14: Concurrency Basics** | Critical sections, `synchronized` block | In `OrderService.placeOrder()`, a `synchronized (INVENTORY_LOCK)` block guards inventory stock checking and deduction, preventing concurrent race conditions. |
| **Advanced: Generics & Streams** | `GenericRepository<T>`, Stream API (`filter`, `map`, `sorted`, `collect`) | `GenericRepository<T>` provides generic entity storage with Stream API methods. Filter and search in `StudentMenu` use functional `Predicate<FoodItem>` lambdas. |
| **Persistence: JDBC & File I/O** | `PreparedStatement`, Transactions, `commit/rollback`, `BufferedWriter` | All SQL queries in `com.canteenx.dao` use `PreparedStatement`. `OrderDAO.createOrder()` uses transactional `setAutoCommit(false)`, `commit()`, and `rollback()`. `ReportExporter` writes CSV and text files using `BufferedWriter` with try-with-resources. |

---

## 5. Setup & Execution Instructions (Evaluation Component 5: 5 Marks)

### Prerequisites
- **JDK 17 or higher** (Tested on JDK 17, 21, and 26).
- **MySQL 8.0 Server** (Service running on port 3306).
- Terminal / Command Prompt / PowerShell.

### Step 1: Database Initialization
1. Log into your local MySQL CLI or MySQL Workbench:
   ```bash
   mysql -u root -p
   ```
2. Run the database schema creation script:
   ```sql
   source f:/Canteenx/sql/schema.sql;
   ```
3. Load sample categories, canteen food items, and inventory:
   ```sql
   source f:/Canteenx/sql/sample_data.sql;
   ```

### Step 2: Database Configuration
Open `src/main/resources/db.properties` and verify your local MySQL credentials:
```properties
db.url=jdbc:mysql://localhost:3306/canteenx_db
db.username=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

---

### Step 3: Compiling & Running

The project includes the standalone `lib/mysql-connector-j-8.0.33.jar` for immediate compilation without requiring external package downloads:

#### Option A: Quick Run via PowerShell / Command Prompt (No Maven required)
1. **Compile all Java source files:**
   ```powershell
   $sources = Get-ChildItem -Path "f:\Canteenx\src\main\java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
   javac -cp "f:\Canteenx\lib\mysql-connector-j-8.0.33.jar" -d "f:\Canteenx\target\classes" $sources
   Copy-Item "f:\Canteenx\src\main\resources\db.properties" "f:\Canteenx\target\classes\db.properties"
   ```

2. **Execute the Application:**
   ```powershell
   java -cp "f:\Canteenx\target\classes;f:\Canteenx\lib\mysql-connector-j-8.0.33.jar" com.canteenx.Main
   ```

#### Option B: Run via Apache Maven
If Maven (`mvn`) is installed on your PATH:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.canteenx.Main"
```

#### Option C: In IDEs (VS Code / IntelliJ IDEA / Eclipse)
1. Open the folder `f:\Canteenx`.
2. Add `lib/mysql-connector-j-8.0.33.jar` as a Referenced Library / Project Dependency.
3. Open `src/main/java/com/canteenx/Main.java`.
4. Click **Run** or press **F5**.

---

## 6. Default User Credentials

| Role | Email | Password | Remarks |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin@canteenx.com` | `admin123` | Default administrator account |
| **Student (Sample 1)** | `rahul@canteenx.com` | `password123` | Student ID: `STU101` |
| **Student (Sample 2)** | `priya@canteenx.com` | `password123` | Student ID: `STU102` |

*New students can also register directly through Option 1 of the Main Menu.*

---

## 7. Sample Console Execution Walkthrough

### 1. Main Welcome Screen
```
============================================================
          WELCOME TO CANTEENX SMART CAMPUS SYSTEM           
    Automated Canteen Ordering & Inventory Management       
============================================================
  Initializing system components...

========================================
             CANTEENX                   
     SMART CAMPUS CANTEEN SYSTEM        
========================================

  1. Student Registration
  2. Student Login
  3. Administrator Login
  4. Exit

  Enter your choice: 
```

### 2. Student Food Menu Browsing
```
==================================================================
  ID   Name                   Category         Price      Status    
==================================================================
  1    Masala Dosa            Breakfast        Rs 60.00   Available 
  2    Idli Sambar (2 pcs)    Breakfast        Rs 40.00   Available 
  3    Aloo Paratha           Breakfast        Rs 50.00   Available 
  4    Veg Thali              Lunch            Rs 120.00  Available 
  5    Paneer Butter Masala   Lunch            Rs 140.00  Available 
  6    Samosa (2 pcs)         Snacks           Rs 30.00   Available 
  7    Veg Grilled Sandwich   Snacks           Rs 50.00   Available 
  8    Veg Burger             Snacks           Rs 60.00   Available 
  9    Masala Chai            Beverages        Rs 15.00   Available 
  10   Cold Coffee            Beverages        Rs 45.00   Available 
==================================================================
```

### 3. Student Order Placement & Unique Token Generation
```
========================================
             CART SUMMARY               
========================================
  No   Item                 Qty   Price      Subtotal  
  --------------------------------------------------
  1    Masala Dosa          1     Rs 60.00   Rs 60.00   
  2    Cold Coffee          2     Rs 45.00   Rs 90.00   
  --------------------------------------------------
  TOTAL AMOUNT PAYABLE: Rs 150.00
========================================
  Confirm order and generate token? (y/n): y

========================================
        ORDER PLACED SUCCESSFULLY!      
========================================
  >>> YOUR ORDER TOKEN: CX-48291 <<<
  Order ID    : 1
  Total Amount: Rs 150.00
  Status      : PLACED
  Please show this token at the counter to collect your food.
========================================
```

### 4. Administrator Dashboard & Low-Stock Alerts
```
========================================
           ADMIN DASHBOARD              
  Logged in as: Admin (ADMIN)
========================================

  Total Orders Placed     : 14
  Total Revenue Collected : Rs 1,840.00
  Active Food Items       : 10
  Low-Stock Warnings      : 2
  Pending Orders (PLACED) : 3
========================================
  [ALERT] 2 item(s) are running low on stock! Check Inventory.
```

---

## 8. Test Cases Summary

| ID | Test Scenario | Input Data | Expected Result | Result |
| :--- | :--- | :--- | :--- | :--- |
| **TC01** | Student registration with valid fields | ID: `STU105`, Name: `Ananya`, Email: `ananya@canteen.com`, 10-digit phone | Student created in database, password hashed with SHA-256 | **PASS** |
| **TC02** | Registration with duplicate email | Email: `rahul@canteenx.com` | Registration rejected with duplicate email warning | **PASS** |
| **TC03** | Student login with wrong password | Email: `rahul@canteenx.com`, Password: `wrong` | Throws `InvalidLoginException`, menu remains active | **PASS** |
| **TC04** | Order placement with sufficient stock | Item 1 x 2 portions | Stock deducted by 2, token generated, order status set to `PLACED` | **PASS** |
| **TC05** | Order placement exceeding available stock | Item 1 x 500 portions | Throws `InsufficientStockException`, order rejected, no partial deduction | **PASS** |
| **TC06** | Admin cancels order | Order ID: `1` | Order status updated to `CANCELLED`, all item stocks restored to inventory | **PASS** |
| **TC07** | Admin low-stock query | Selection: Option 4.4 | Low-stock items ordered with `PriorityQueue` by lowest stock first | **PASS** |
| **TC08** | Export sales report | Selection: Option 6.5 | File `reports/sales_report_YYYY-MM-DD.csv` generated via `BufferedWriter` | **PASS** |
| **TC09** | Record food wastage | Item: `Masala Dosa`, Qty: `3`, Reason: `Leftover` | Wastage record saved to database, exported via Option 7.4 | **PASS** |
| **TC10** | Safe terminal input validation | Enter letters for numeric menu options | Safely detected with `[ERROR] Invalid choice`, no crash | **PASS** |

---

## 9. Academic Evaluation Checklist (Chitkara University)

- [x] **Component 1 (3 Marks) Problem Statement:** Clearly defined campus canteen problem, student and administrator roles, operational context.
- [x] **Component 2 (2 Marks) Objectives & Scope:** Explicit objectives, measurable scope boundaries, realistic campus canteen constraints.
- [x] **Component 3 (9 Marks) Design & Prototype:** 3-tier modular architecture (Model-DAO-Service-UI), normalized MySQL schema with 7 tables, working prototype.
- [x] **Component 4 (6 Marks) Course Concepts Integration:** Lectures 1 through 14 thoroughly demonstrated (OOP, Exceptions, Collections, Comparable/Comparator, Threads, Runnable, Daemon, Synchronized, JDBC, Streams, Generics, File I/O).
- [x] **Component 5 (5 Marks) Code Quality & Documentation:** Comprehensive Javadoc documentation, clean package structure, error resilience, build/run guides.

---
*Created for Academic Evaluation - Chitkara University.*
