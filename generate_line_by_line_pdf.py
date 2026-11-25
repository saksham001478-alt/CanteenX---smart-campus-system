import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, PageBreak, HRFlowable, Table, TableStyle
)
from reportlab.pdfgen import canvas

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_decorations(num_pages)
            super().showPage()
        super().save()

    def draw_page_decorations(self, page_count):
        self.saveState()
        self.setFont("Helvetica-Bold", 8)
        self.setFillColor(colors.HexColor("#475569"))
        
        # Header (pages after cover)
        if self._pageNumber > 1:
            self.drawString(50, 11 * 72 - 36, "CanteenX – Complete Line-by-Line Code Explanation Guide")
            self.drawRightString(8.5 * 72 - 50, 11 * 72 - 36, "Chitkara University (25CSE0202)")
            self.setStrokeColor(colors.HexColor("#CBD5E1"))
            self.setLineWidth(0.5)
            self.line(50, 11 * 72 - 42, 8.5 * 72 - 50, 11 * 72 - 42)
            
        # Footer
        footer_text = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(8.5 * 72 - 50, 28, footer_text)
        self.drawString(50, 28, "Programming in Java | Evaluation 1 Viva & Technical Walkthrough")
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.5)
        self.line(50, 38, 8.5 * 72 - 50, 38)
        self.restoreState()

def create_line_by_line_pdf(filename="f:/Canteenx/CanteenX_Line_By_Line_Code_Explanation.pdf"):
    doc = SimpleDocTemplate(
        filename,
        pagesize=letter,
        leftMargin=50,
        rightMargin=50,
        topMargin=50,
        bottomMargin=50
    )
    
    styles = getSampleStyleSheet()
    
    title_style = ParagraphStyle(
        'DocTitle',
        fontName='Helvetica-Bold',
        fontSize=20,
        leading=24,
        textColor=colors.HexColor("#0F172A"),
        spaceAfter=4
    )
    
    subtitle_style = ParagraphStyle(
        'DocSubtitle',
        fontName='Helvetica',
        fontSize=10.5,
        leading=14,
        textColor=colors.HexColor("#475569"),
        spaceAfter=12
    )
    
    h1_style = ParagraphStyle(
        'H1',
        fontName='Helvetica-Bold',
        fontSize=13,
        leading=17,
        textColor=colors.HexColor("#1E3A8A"),
        spaceBefore=14,
        spaceAfter=6,
        keepWithNext=True
    )
    
    h2_style = ParagraphStyle(
        'H2',
        fontName='Helvetica-Bold',
        fontSize=10.5,
        leading=14,
        textColor=colors.HexColor("#0369A1"),
        spaceBefore=10,
        spaceAfter=4,
        keepWithNext=True
    )
    
    body = ParagraphStyle(
        'Body',
        fontName='Helvetica',
        fontSize=8.5,
        leading=12,
        textColor=colors.HexColor("#1E293B"),
        spaceAfter=4
    )
    
    code_box = ParagraphStyle(
        'CodeSnippet',
        fontName='Courier-Bold',
        fontSize=8,
        leading=11,
        textColor=colors.HexColor("#0F172A")
    )

    bullet_style = ParagraphStyle(
        'Bullet',
        fontName='Helvetica',
        fontSize=8.5,
        leading=12,
        textColor=colors.HexColor("#334155"),
        leftIndent=12,
        firstLineIndent=-8,
        spaceAfter=3
    )

    story = []
    
    # Title Banner
    story.append(Paragraph("CanteenX: Line-by-Line Code Explanation", title_style))
    story.append(Paragraph("<b>Course:</b> Programming in Java (25CSE0202) | <b>Chitkara University</b><br/>"
                           "<b>Evaluation:</b> Continuous Evaluation 1 (Lectures 1–14 | 25 Marks)<br/>"
                           "<b>Document Purpose:</b> Exhaustive, line-by-line explanation of every keyword, method, variable, constructor, and class in the project.", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.5, color=colors.HexColor("#2563EB"), spaceAfter=12))

    def add_code_block(code_text):
        escaped = code_text.replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>")
        p = Paragraph(escaped, code_box)
        t = Table([[p]], colWidths=[512])
        t.setStyle(TableStyle([
            ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F1F5F9")),
            ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#CBD5E1")),
            ('TOPPADDING', (0,0), (-1,-1), 5),
            ('BOTTOMPADDING', (0,0), (-1,-1), 5),
            ('LEFTPADDING', (0,0), (-1,-1), 8),
            ('RIGHTPADDING', (0,0), (-1,-1), 8),
        ]))
        story.append(t)
        story.append(Spacer(1, 4))

    # =========================================================================
    # SECTION 1: MODEL PACKAGE
    # =========================================================================
    story.append(Paragraph("SECTION 1: MODEL PACKAGE (com.canteenx.model)", h1_style))
    story.append(Paragraph("These classes represent the fundamental business entities and demonstrate core Object-Oriented Programming (OOP) concepts: Inheritance, Encapsulation, Polymorphism, Abstraction, and Interfaces.", body))
    
    # 1. User.java
    story.append(Paragraph("1. User.java (Abstract Base Class)", h2_style))
    add_code_block("package com.canteenx.model;\n\npublic abstract class User {\n    private int id;\n    private String name;\n    private String email;\n    private String password;\n    private String phone;\n    private String role;\n\n    public User() { }\n\n    public User(int id, String name, String email, String password, String phone, String role) {\n        this.id = id;\n        this.name = name;\n        this.email = email;\n        this.password = password;\n        this.phone = phone;\n        this.role = role;\n    }\n\n    public abstract void displayInfo();\n\n    public int getId() { return this.id; }\n    public void setId(int id) { this.id = id; }\n    public String getName() { return this.name; }\n    // ... getters & setters for all fields\n}")
    
    story.append(Paragraph("<b>Line-by-Line Breakdown:</b>", body))
    story.append(Paragraph("• <b>package com.canteenx.model;</b>: Places this class inside the model package namespace.", bullet_style))
    story.append(Paragraph("• <b>public abstract class User {</b>: Declares an <b>abstract class</b>. It cannot be directly instantiated using <code>new User()</code>. It serves as a blueprint for <code>Student</code> and <code>Admin</code>.", bullet_style))
    story.append(Paragraph("• <b>private int id; ... private String role;</b>: <b>Encapsulation</b>. All variables are marked <code>private</code> so external code cannot mutate them directly.", bullet_style))
    story.append(Paragraph("• <b>public User() { }</b>: Default constructor allowing empty object instantiation.", bullet_style))
    story.append(Paragraph("• <b>public User(...) { this.id = id; ... }</b>: Parameterized constructor. The <b>this</b> keyword resolves variable shadowing between parameter names and instance variables.", bullet_style))
    story.append(Paragraph("• <b>public abstract void displayInfo();</b>: <b>Polymorphism & Abstraction</b>. An abstract method without a body. Enforces that every subclass must implement its own version.", bullet_style))
    story.append(Paragraph("• <b>public int getId() { return this.id; }</b>: Public getter methods providing safe, read-only access to private fields.", bullet_style))
    story.append(Spacer(1, 6))

    # 2. Student.java
    story.append(Paragraph("2. Student.java (Inherits from User)", h2_style))
    add_code_block("package com.canteenx.model;\n\npublic class Student extends User {\n    private String studentId;\n    private static final String ROLE = \"STUDENT\";\n\n    public Student() {\n        super();\n        super.setRole(ROLE);\n    }\n\n    public Student(int id, String studentId, String name, String email, String password, String phone) {\n        super(id, name, email, password, phone, ROLE);\n        this.studentId = studentId;\n    }\n\n    @Override\n    public void displayInfo() {\n        System.out.println(\"  Student ID : \" + this.studentId);\n        System.out.println(\"  Name       : \" + getName());\n        System.out.println(\"  Email      : \" + getEmail());\n        System.out.println(\"  Phone      : \" + getPhone());\n    }\n}")
    
    story.append(Paragraph("<b>Line-by-Line Breakdown:</b>", body))
    story.append(Paragraph("• <b>public class Student extends User {</b>: <b>Inheritance</b>. The <code>extends</code> keyword establishes an IS-A relationship; <code>Student</code> inherits all fields from <code>User</code>.", bullet_style))
    story.append(Paragraph("• <b>private String studentId;</b>: Adds a student-specific property (e.g. 'STU101').", bullet_style))
    story.append(Paragraph("• <b>private static final String ROLE = \"STUDENT\";</b>: Constant identifier shared across all student instances.", bullet_style))
    story.append(Paragraph("• <b>super(id, name, email, password, phone, ROLE);</b>: The <b>super</b> keyword calls the parent constructor (<code>User</code>) to initialize inherited attributes.", bullet_style))
    story.append(Paragraph("• <b>@Override public void displayInfo()</b>: <b>Polymorphic Method Overriding</b>. Implements the abstract contract from <code>User</code> to display formatted student credentials.", bullet_style))
    story.append(Spacer(1, 6))

    # 3. Admin.java
    story.append(Paragraph("3. Admin.java (Inherits from User)", h2_style))
    add_code_block("package com.canteenx.model;\n\npublic class Admin extends User {\n    private static final String ROLE = \"ADMIN\";\n\n    public Admin(int id, String name, String email, String password, String phone) {\n        super(id, name, email, password, phone, ROLE);\n    }\n\n    @Override\n    public void displayInfo() {\n        System.out.println(\"  Administrator: \" + getName() + \" | Email: \" + getEmail());\n    }\n}")
    story.append(Paragraph("• <b>super(...)</b> passes admin details to <code>User</code> and sets the role to 'ADMIN'.<br/>"
                           "• Overrides <code>displayInfo()</code> to output administrator-specific information.", body))
    story.append(Spacer(1, 6))

    story.append(PageBreak())

    # 4. FoodItem.java
    story.append(Paragraph("4. FoodItem.java (Implements Comparable)", h2_style))
    add_code_block("package com.canteenx.model;\n\npublic class FoodItem implements Comparable<FoodItem> {\n    private int id;\n    private int categoryId;\n    private String name;\n    private String description;\n    private double price;\n    private boolean available;\n    private int stock = 20;\n    private transient String categoryName;\n\n    public FoodItem(int id, int categoryId, String name, String description, double price, boolean available, String categoryName) {\n        this.id = id;\n        this.categoryId = categoryId;\n        this.name = name;\n        this.description = description;\n        this.price = price;\n        this.available = available;\n        this.categoryName = categoryName;\n    }\n\n    @Override\n    public int compareTo(FoodItem other) {\n        return Double.compare(this.price, other.price);\n    }\n\n    public int getStock() { return this.stock; }\n    public void setStock(int stock) { this.stock = stock; }\n}")
    
    story.append(Paragraph("<b>Line-by-Line Breakdown:</b>", body))
    story.append(Paragraph("• <b>implements Comparable&lt;FoodItem&gt;</b>: <b>Interfaces</b>. Grants natural sorting capabilities to <code>FoodItem</code> objects.", bullet_style))
    story.append(Paragraph("• <b>private int stock = 20;</b>: Tracks real-time quantity on hand in the canteen inventory.", bullet_style))
    story.append(Paragraph("• <b>@Override public int compareTo(FoodItem other)</b>: <b>Comparable Interface (Lec 8)</b>. Compares <code>this.price</code> with <code>other.price</code>. Returns negative if this is cheaper, 0 if equal, positive if more expensive. Enables <code>Collections.sort()</code> to sort menu items by price.", bullet_style))
    story.append(Spacer(1, 6))

    # 5. Order.java & OrderItem.java
    story.append(Paragraph("5. Order.java & OrderItem.java", h2_style))
    add_code_block("// In OrderItem.java:\npublic OrderItem(int id, int orderId, int foodItemId, String foodItemName, int quantity, double price) {\n    this.foodItemId = foodItemId;\n    this.foodItemName = foodItemName;\n    this.quantity = quantity;\n    this.price = price;\n    this.subtotal = price * quantity; // Auto-calculated\n}\n\n// In Order.java:\nprivate List<OrderItem> items = new ArrayList<>(); // Collections Framework\n\npublic double calculateTotal() {\n    this.totalAmount = items.stream().mapToDouble(OrderItem::getSubtotal).sum();\n    return this.totalAmount;\n}")
    story.append(Paragraph("• <b>List&lt;OrderItem&gt; items = new ArrayList&lt;&gt;();</b>: Uses an <code>ArrayList</code> to store multiple food items in a single customer order.", bullet_style))
    story.append(Paragraph("• <b>this.subtotal = price * quantity;</b>: Automatically calculates the row total inside the constructor.", bullet_style))
    story.append(Paragraph("• <b>calculateTotal()</b>: Uses Java Streams to sum up all item subtotals into the grand total.", bullet_style))
    story.append(Spacer(1, 8))

    # =========================================================================
    # SECTION 2: EXCEPTIONS PACKAGE
    # =========================================================================
    story.append(Paragraph("SECTION 2: CUSTOM EXCEPTIONS (com.canteenx.exceptions)", h1_style))
    add_code_block("public class InvalidLoginException extends Exception {\n    public InvalidLoginException(String message) { super(message); }\n}\n\npublic class InsufficientStockException extends Exception {\n    public InsufficientStockException(String message) { super(message); }\n}")
    story.append(Paragraph("• <b>extends Exception</b>: Makes them <b>Checked Exceptions</b> (Lectures 3–4). The Java compiler forces the calling code to handle them using <code>try-catch</code>.", bullet_style))
    story.append(Paragraph("• <b>super(message)</b>: Passes custom error text to Java's base <code>Throwable</code> class.", bullet_style))
    story.append(Paragraph("• <b>Why used:</b> When stock runs out or login fails, throwing these exceptions allows the business logic to halt cleanly and notify the UI without crashing the program.", bullet_style))
    story.append(Spacer(1, 8))

    story.append(PageBreak())

    # =========================================================================
    # SECTION 3: DATABASE PACKAGE
    # =========================================================================
    story.append(Paragraph("SECTION 3: DATABASE LAYER (com.canteenx.database)", h1_style))
    
    # DBConnection
    story.append(Paragraph("1. DBConnection.java (Singleton JDBC Manager)", h2_style))
    add_code_block("public final class DBConnection {\n    private static Connection connection = null;\n    private static Boolean available = null;\n\n    private DBConnection() { }\n\n    public static boolean isAvailable() {\n        if (available != null) return available;\n        try {\n            Connection conn = getConnection();\n            available = (conn != null && !conn.isClosed());\n        } catch (Exception e) { available = false; }\n        return available;\n    }\n\n    public static Connection getConnection() throws SQLException {\n        if (connection == null || connection.isClosed()) {\n            Class.forName(\"com.mysql.cj.jdbc.Driver\");\n            connection = DriverManager.getConnection(url, user, pass);\n        }\n        return connection;\n    }\n}")
    story.append(Paragraph("• <b>private static Connection connection = null;</b>: <b>Singleton Pattern</b>. Ensures only one database connection is created and shared across the entire application.", bullet_style))
    story.append(Paragraph("• <b>private DBConnection() { }</b>: Private constructor prevents instantiation via <code>new DBConnection()</code>.", bullet_style))
    story.append(Paragraph("• <b>Class.forName(\"com.mysql.cj.jdbc.Driver\");</b>: Dynamically loads the MySQL driver bytecode into the JVM.", bullet_style))
    story.append(Paragraph("• <b>isAvailable()</b>: Pings MySQL once. If MySQL is offline, it safely returns <code>false</code>, triggering Standalone Mode without crashing.", bullet_style))
    story.append(Spacer(1, 6))

    # CanteenDataManager
    story.append(Paragraph("2. CanteenDataManager.java (Central Engine & Synchronization)", h2_style))
    add_code_block("public class CanteenDataManager {\n    private static CanteenDataManager instance;\n\n    private final Map<Integer, FoodItem> foodItemMap = new HashMap<>();\n    private final Map<String, User> userMap = new HashMap<>();\n    private final List<Order> orderList = new ArrayList<>();\n    private final Queue<Order> kitchenQueue = new LinkedList<>();\n\n    public static synchronized CanteenDataManager getInstance() {\n        if (instance == null) instance = new CanteenDataManager();\n        return instance;\n    }\n\n    public synchronized boolean deductStock(int foodItemId, int quantity) throws InsufficientStockException {\n        FoodItem item = foodItemMap.get(foodItemId);\n        if (item.getStock() < quantity) {\n            throw new InsufficientStockException(\"Not enough stock for '\" + item.getName() + \"'\");\n        }\n        item.setStock(item.getStock() - quantity);\n        return true;\n    }\n}")
    story.append(Paragraph("• <b>Map&lt;Integer, FoodItem&gt; foodItemMap = new HashMap&lt;&gt;();</b>: <b>HashMap</b> provides instantaneous $O(1)$ lookup for food items by ID.", bullet_style))
    story.append(Paragraph("• <b>Queue&lt;Order&gt; kitchenQueue = new LinkedList&lt;&gt;();</b>: <b>Queue (FIFO)</b> manages pending customer orders in first-come, first-served order for the kitchen.", bullet_style))
    story.append(Paragraph("• <b>public synchronized boolean deductStock(...)</b>: <b>Synchronization (Lec 13–14)</b>. The <code>synchronized</code> keyword locks this method so concurrent student threads cannot read and decrement the same stock concurrently (prevents race conditions).", bullet_style))
    story.append(Spacer(1, 8))

    story.append(PageBreak())

    # =========================================================================
    # SECTION 4: UTILITIES
    # =========================================================================
    story.append(Paragraph("SECTION 4: UTILITY PACKAGE (com.canteenx.util)", h1_style))
    story.append(Paragraph("InputValidator.java (Regex & Safe Scanner Parsing)", h2_style))
    add_code_block("public final class InputValidator {\n    private static final Pattern EMAIL_PATTERN = Pattern.compile(\"^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$\");\n    private static final Pattern PHONE_PATTERN = Pattern.compile(\"^\\\\d{10}$\");\n\n    public static int readIntChoice(Scanner scanner) {\n        try {\n            String line = scanner.nextLine().trim();\n            return Integer.parseInt(line);\n        } catch (NumberFormatException e) {\n            return -1;\n        }\n    }\n}")
    story.append(Paragraph("• <b>Pattern.compile(...)</b>: <b>Regex (Lec 2)</b>. Verifies valid email patterns and 10-digit phone formats.", bullet_style))
    story.append(Paragraph("• <b>Integer.parseInt(line) inside try-catch</b>: <b>Wrapper Classes</b>. Standard <code>scanner.nextInt()</code> crashes if a user types letters. This method reads raw strings and converts them safely, returning <code>-1</code> on invalid input.", bullet_style))
    story.append(Spacer(1, 8))

    # =========================================================================
    # SECTION 5: USER INTERFACE PACKAGE
    # =========================================================================
    story.append(Paragraph("SECTION 5: USER INTERFACE (com.canteenx.ui)", h1_style))
    
    story.append(Paragraph("1. MainMenu.java", h2_style))
    story.append(Paragraph("Main entry console loop. Displays registration, student login, admin login, and exit options. Uses a <code>while(running)</code> loop and <code>switch(choice)</code> to direct user actions.", body))
    story.append(Spacer(1, 4))

    story.append(Paragraph("2. StudentMenu.java", h2_style))
    add_code_block("// Search & Sort (Comparable vs Comparator):\nif (opt == 2) {\n    Collections.sort(items); // Natural order via Comparable (Low to High)\n} else if (opt == 3) {\n    items.sort(Comparator.comparingDouble(FoodItem::getPrice).reversed()); // High to Low\n}\n\n// Order History (Iterator traversal):\nIterator<Order> it = history.iterator();\nwhile (it.hasNext()) {\n    Order o = it.next();\n    System.out.println(o.getOrderToken() + \" | Rs \" + o.getTotalAmount());\n}")
    story.append(Paragraph("• <b>Collections.sort(items)</b>: Invokes <code>compareTo()</code> from <code>FoodItem</code> to sort items from lowest to highest price.", bullet_style))
    story.append(Paragraph("• <b>Comparator.comparingDouble(...).reversed()</b>: Demonstrates custom comparator for reverse price sorting.", bullet_style))
    story.append(Paragraph("• <b>Iterator&lt;Order&gt;</b>: Demonstrates safe, standard Java collection iteration.", bullet_style))
    story.append(Spacer(1, 4))

    story.append(Paragraph("3. AdminMenu.java", h2_style))
    add_code_block("// Low-Stock Alerts (PriorityQueue):\nPriorityQueue<FoodItem> lowStockPQ = new PriorityQueue<>(\n    Comparator.comparingInt(FoodItem::getStock)\n);\nfor (FoodItem item : all) if (item.getStock() <= 10) lowStockPQ.add(item);\nwhile (!lowStockPQ.isEmpty()) {\n    FoodItem item = lowStockPQ.poll(); // Lowest stock item is polled first!\n}\n\n// File Export (File I/O):\ntry (PrintWriter writer = new PrintWriter(new FileWriter(\"reports/sales_report.txt\"))) {\n    writer.println(\"CanteenX Sales Report\");\n    for (Order o : orders) writer.println(o.getOrderToken() + \" Rs \" + o.getTotalAmount());\n}")
    story.append(Paragraph("• <b>PriorityQueue&lt;FoodItem&gt;</b>: Priority heap ordered by <code>FoodItem::getStock</code> ascending. Items with the lowest inventory automatically emerge first.", bullet_style))
    story.append(Paragraph("• <b>PrintWriter & FileWriter</b>: <b>File Handling (File I/O)</b>. Exports formatted text reports to disk using try-with-resources.", bullet_style))
    story.append(Spacer(1, 8))

    story.append(PageBreak())

    # =========================================================================
    # SECTION 6: ENTRY POINT & MULTITHREADING
    # =========================================================================
    story.append(Paragraph("SECTION 6: ENTRY POINT & THREAD LIFECYCLE (Main.java)", h1_style))
    add_code_block("public class Main {\n    public static void main(String[] args) {\n        CanteenDataManager dataManager = CanteenDataManager.getInstance();\n\n        // 1. Spawning Daemon Background Thread (Lectures 9-12)\n        Thread kitchenThread = new Thread(new KitchenOrderProcessor(dataManager), \"KitchenThread\");\n        kitchenThread.setDaemon(true); // Daemon thread terminates on program exit\n        kitchenThread.start();         // State: NEW -> RUNNABLE\n\n        Scanner scanner = new Scanner(System.in);\n        try {\n            MainMenu mainMenu = new MainMenu(scanner);\n            mainMenu.display();\n        } finally {\n            if (kitchenThread.isAlive()) kitchenThread.interrupt(); // State: TERMINATED\n            DBConnection.closeConnection();\n            scanner.close();\n        }\n    }\n\n    private static class KitchenOrderProcessor implements Runnable {\n        @Override\n        public void run() {\n            try {\n                while (!Thread.currentThread().isInterrupted()) {\n                    Thread.sleep(10000); // State: TIMED_WAITING\n                    Queue<Order> queue = dataManager.getKitchenQueue();\n                    if (!queue.isEmpty()) {\n                        Order current = queue.poll();\n                        if (current != null && \"PLACED\".equalsIgnoreCase(current.getStatus())) {\n                            current.setStatus(\"PREPARING\");\n                        }\n                    }\n                }\n            } catch (InterruptedException e) {\n                Thread.currentThread().interrupt();\n            }\n        }\n    }\n}")
    
    story.append(Paragraph("<b>Line-by-Line Breakdown:</b>", body))
    story.append(Paragraph("• <b>Thread kitchenThread = new Thread(new KitchenOrderProcessor(dataManager), \"KitchenThread\");</b>: Creates a new thread instance using the <code>Runnable</code> interface (State: <b>NEW</b>).", bullet_style))
    story.append(Paragraph("• <b>kitchenThread.setDaemon(true);</b>: Marks the thread as a <b>Daemon thread</b>. It executes quietly in the background and does not block the JVM from shutting down when the user chooses Exit.", bullet_style))
    story.append(Paragraph("• <b>kitchenThread.start();</b>: Registers the thread with the operating system thread scheduler (State: <b>RUNNABLE</b>).", bullet_style))
    story.append(Paragraph("• <b>Thread.sleep(10000);</b>: Puts the thread to sleep for 10 seconds (State: <b>TIMED_WAITING</b>) before checking the kitchen queue again.", bullet_style))
    story.append(Paragraph("• <b>kitchenThread.interrupt();</b>: Sends an interrupt signal during application shutdown to wake the thread from sleep and terminate it cleanly (State: <b>TERMINATED</b>).", bullet_style))
    story.append(Paragraph("• <b>finally block</b>: Guarantees that scanner streams, background threads, and database connections are closed cleanly.", bullet_style))

    doc.build(story, canvasmaker=NumberedCanvas)
    print("Line-by-Line PDF successfully generated: " + filename)

if __name__ == "__main__":
    create_line_by_line_pdf()
