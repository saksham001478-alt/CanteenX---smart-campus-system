import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, HRFlowable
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
            self.drawString(54, 11 * 72 - 36, "CanteenX – Java Concepts & Academic Viva Reference Guide")
            self.drawRightString(8.5 * 72 - 54, 11 * 72 - 36, "Programming in Java (25CSE0202)")
            self.setStrokeColor(colors.HexColor("#CBD5E1"))
            self.setLineWidth(0.5)
            self.line(54, 11 * 72 - 42, 8.5 * 72 - 54, 11 * 72 - 42)
            
        # Footer
        footer_text = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(8.5 * 72 - 54, 30, footer_text)
        self.drawString(54, 30, "Chitkara University | Continuous Evaluation 1 (Lectures 1–14)")
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.5)
        self.line(54, 42, 8.5 * 72 - 54, 42)
        self.restoreState()

def create_concepts_pdf(filename="f:/Canteenx/CanteenX_Java_Concepts_Guide.pdf"):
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
        'MainTitle',
        parent=styles['Heading1'],
        fontName='Helvetica-Bold',
        fontSize=22,
        leading=26,
        textColor=colors.HexColor("#0F172A"),
        spaceAfter=4
    )
    
    subtitle_style = ParagraphStyle(
        'SubTitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=11,
        leading=15,
        textColor=colors.HexColor("#475569"),
        spaceAfter=12
    )
    
    section_h1 = ParagraphStyle(
        'SecH1',
        parent=styles['Heading1'],
        fontName='Helvetica-Bold',
        fontSize=14,
        leading=18,
        textColor=colors.HexColor("#1E3A8A"),
        spaceBefore=12,
        spaceAfter=6,
        keepWithNext=True
    )
    
    concept_h2 = ParagraphStyle(
        'ConH2',
        parent=styles['Heading2'],
        fontName='Helvetica-Bold',
        fontSize=11,
        leading=14,
        textColor=colors.HexColor("#0369A1"),
        spaceBefore=8,
        spaceAfter=3,
        keepWithNext=True
    )
    
    body = ParagraphStyle(
        'BodyTxt',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9,
        leading=13,
        textColor=colors.HexColor("#1E293B"),
        spaceAfter=5
    )
    
    code_box = ParagraphStyle(
        'CodeSnippet',
        parent=styles['Normal'],
        fontName='Courier',
        fontSize=8,
        leading=11,
        textColor=colors.HexColor("#0F172A"),
        spaceAfter=4
    )
    
    viva_tip = ParagraphStyle(
        'VivaTip',
        parent=styles['Normal'],
        fontName='Helvetica-Oblique',
        fontSize=8.5,
        leading=12,
        textColor=colors.HexColor("#065F46"),
        spaceAfter=6
    )
    
    th_style = ParagraphStyle('TH', fontName='Helvetica-Bold', fontSize=8, leading=10, textColor=colors.white)
    td_style = ParagraphStyle('TD', fontName='Helvetica', fontSize=8, leading=10, textColor=colors.HexColor("#1E293B"))

    story = []
    
    # Header Banner
    story.append(Paragraph("CanteenX: Java Concepts Master Guide", title_style))
    story.append(Paragraph("<b>Course:</b> Programming in Java (25CSE0202) | <b>Chitkara University</b><br/>"
                           "<b>Evaluation:</b> Continuous Evaluation 1 (Lectures 1–14 | 25 Marks)<br/>"
                           "<b>Purpose:</b> Comprehensive mapping of all syllabus concepts to working Java code with exact Viva answers.", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.5, color=colors.HexColor("#2563EB"), spaceAfter=10))

    # Master Table
    story.append(Paragraph("Master Concepts Quick-Reference Matrix", section_h1))
    
    matrix = [
        [Paragraph("Category", th_style), Paragraph("Java Concept", th_style), Paragraph("Where in Project", th_style), Paragraph("Role in System", th_style)],
        [Paragraph("OOP", td_style), Paragraph("Abstract Classes", td_style), Paragraph("model/User.java", td_style), Paragraph("Base user template; prevents empty user accounts.", td_style)],
        [Paragraph("OOP", td_style), Paragraph("Inheritance", td_style), Paragraph("Student.java, Admin.java", td_style), Paragraph("Subclasses inherit common user fields via super().", td_style)],
        [Paragraph("OOP", td_style), Paragraph("Encapsulation", td_style), Paragraph("All model classes", td_style), Paragraph("Private fields with public getters/setters.", td_style)],
        [Paragraph("OOP", td_style), Paragraph("Polymorphism", td_style), Paragraph("displayInfo() in Student/Admin", td_style), Paragraph("Subclasses override method for customized output.", td_style)],
        [Paragraph("OOP", td_style), Paragraph("Interfaces", td_style), Paragraph("Comparable in FoodItem.java", td_style), Paragraph("compareTo() sorts food items naturally by price.", td_style)],
        [Paragraph("Strings", td_style), Paragraph("Regex & Parsing", td_style), Paragraph("util/InputValidator.java", td_style), Paragraph("Validates email & phone; safe Integer.parseInt().", td_style)],
        [Paragraph("Exceptions", td_style), Paragraph("Custom Exceptions", td_style), Paragraph("exceptions/ package", td_style), Paragraph("InvalidLoginException & InsufficientStockException.", td_style)],
        [Paragraph("Collections", td_style), Paragraph("ArrayList", td_style), Paragraph("StudentMenu.java", td_style), Paragraph("Dynamic cart storing OrderItem elements.", td_style)],
        [Paragraph("Collections", td_style), Paragraph("HashMap", td_style), Paragraph("CanteenDataManager.java", td_style), Paragraph("O(1) instant food lookup & user credentials map.", td_style)],
        [Paragraph("Collections", td_style), Paragraph("PriorityQueue", td_style), Paragraph("AdminMenu.java", td_style), Paragraph("Orders low-stock items (lowest stock first).", td_style)],
        [Paragraph("Collections", td_style), Paragraph("Queue (LinkedList)", td_style), Paragraph("CanteenDataManager.java", td_style), Paragraph("FIFO order pipeline for kitchen food preparation.", td_style)],
        [Paragraph("Collections", td_style), Paragraph("Iterator", td_style), Paragraph("StudentMenu.java", td_style), Paragraph("Traverses order history safely.", td_style)],
        [Paragraph("Threads", td_style), Paragraph("Thread & Runnable", td_style), Paragraph("Main.java (KitchenThread)", td_style), Paragraph("Concurrent background food preparation task.", td_style)],
        [Paragraph("Threads", td_style), Paragraph("Daemon Thread", td_style), Paragraph("setDaemon(true)", td_style), Paragraph("Auto-closes background thread when user exits.", td_style)],
        [Paragraph("Concurrency", td_style), Paragraph("synchronized (Lec 13-14)", td_style), Paragraph("deductStock() method", td_style), Paragraph("Prevents simultaneous orders from overselling stock.", td_style)],
        [Paragraph("File I/O", td_style), Paragraph("PrintWriter & FileWriter", td_style), Paragraph("AdminMenu.java", td_style), Paragraph("Exports revenue report to reports/sales_report.txt.", td_style)],
        [Paragraph("Database", td_style), Paragraph("JDBC PreparedStatement", td_style), Paragraph("database/ & dao/ packages", td_style), Paragraph("Safe SQL parameterization + in-memory fallback.", td_style)],
    ]
    t_mat = Table(matrix, colWidths=[65, 115, 130, 200])
    t_mat.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#1E3A8A")),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor("#CBD5E1")),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor("#F8FAFC")]),
        ('TOPPADDING', (0,0), (-1,-1), 3),
        ('BOTTOMPADDING', (0,0), (-1,-1), 3),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
    ]))
    story.append(t_mat)
    story.append(PageBreak())

    # =========================================================================
    # DETAILED CONCEPTS SECTIONS
    # =========================================================================
    
    # 1. OOP
    story.append(Paragraph("1. Object-Oriented Programming (OOP) Foundations (Lecture 1)", section_h1))
    
    story.append(Paragraph("A. Abstraction & Abstract Classes", concept_h2))
    story.append(Paragraph("<b>Implementation:</b> <code>com.canteenx.model.User</code> is an <b>abstract class</b> that contains fields common to all users (id, name, email, password, phone, role) and defines the abstract method <code>public abstract void displayInfo();</code>.", body))
    story.append(Paragraph("<b>Why it is used:</b> In our canteen system, there is no generic user. Every user is either a Student or an Administrator. Making <code>User</code> abstract guarantees that nobody can do <code>new User()</code>, preventing invalid, role-less user accounts.", body))
    story.append(Paragraph("<b>Viva Answer:</b> <i>'We made User abstract because every user must have a specific role (Student or Admin). It acts as a superclass blueprint and enforces that subclasses implement displayInfo().'</i>", viva_tip))

    story.append(Paragraph("B. Inheritance & Subclassing", concept_h2))
    story.append(Paragraph("<b>Implementation:</b> <code>Student extends User</code> and <code>Admin extends User</code> inherit all parent variables and methods, promoting code reuse.", body))
    story.append(Paragraph("<b>Keywords:</b> Subclass constructors use <code>super(id, name, email, password, phone, role)</code> to invoke the parent constructor, and <code>this.studentId = studentId</code> to initialize their own attributes.", body))

    story.append(Paragraph("C. Encapsulation", concept_h2))
    story.append(Paragraph("<b>Implementation:</b> All instance variables across <code>FoodItem</code>, <code>Order</code>, and <code>User</code> are marked <code>private</code>. Access is strictly controlled through <code>public</code> getters and setters (e.g., <code>getPrice()</code>, <code>setStock(...)</code>).", body))
    story.append(Paragraph("<b>Why it is used:</b> Protects sensitive data (such as inventory stock and prices) from being modified illegally by other classes without validation.", body))

    story.append(Paragraph("D. Polymorphism & Method Overriding", concept_h2))
    story.append(Paragraph("<b>Implementation:</b> Both <code>Student</code> and <code>Admin</code> override <code>displayInfo()</code> with role-specific formatted outputs. At runtime, when calling <code>user.displayInfo()</code>, Java dynamically executes the appropriate child version.", body))

    story.append(Paragraph("E. Interfaces & Comparable", concept_h2))
    story.append(Paragraph("<b>Implementation:</b> <code>FoodItem implements Comparable&lt;FoodItem&gt;</code> by implementing <code>compareTo(FoodItem other)</code> to compare prices.", body))
    story.append(Paragraph("<b>Why it is used:</b> Provides the natural sorting order so calling <code>Collections.sort(menuList)</code> automatically arranges food from cheapest to most expensive.", body))
    story.append(Spacer(1, 8))

    # 2. Strings & Wrappers
    story.append(Paragraph("2. Strings, Formatting & Wrapper Classes (Lecture 2)", section_h1))
    story.append(Paragraph("<b>Regular Expressions:</b> <code>InputValidator.java</code> validates user inputs before processing: email must match <code>^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$</code> and phone numbers must be exactly 10 digits.", body))
    story.append(Paragraph("<b>Wrapper Classes & Safe Parsing:</b> Instead of <code>Scanner.nextInt()</code> (which leaves trailing newlines and crashes on letters), we read full lines with <code>scanner.nextLine()</code> and safely parse using <code>Integer.parseInt()</code> and <code>Double.parseDouble()</code> inside try-catch blocks.", body))
    story.append(Paragraph("<b>Formatted Console Tables:</b> Uses <code>System.out.printf(\"%-4d %-22s Rs %-7.2f %-8d%n\", id, name, price, stock)</code> for aligned tabular receipts and menus.", body))
    story.append(Spacer(1, 8))

    story.append(PageBreak())

    # 3. Exceptions
    story.append(Paragraph("3. Exception Handling & Robustness (Lectures 3–4)", section_h1))
    story.append(Paragraph("<b>Custom Checked Exceptions:</b>", concept_h2))
    story.append(Paragraph("• <code>InvalidLoginException</code>: Thrown when entered credentials do not match any registered student or admin.<br/>"
                           "• <code>InsufficientStockException</code>: Thrown when requested meal portions exceed currently available inventory.<br/>"
                           "• <code>InvalidOrderException</code>: Thrown when placing an empty cart or cancelling an already completed order.", body))
    story.append(Paragraph("<b>Exception Propagation:</b> Exceptions are thrown in <code>CanteenDataManager</code> (data layer), propagated upward through the call stack, and cleanly caught in <code>StudentMenu</code> or <code>AdminMenu</code> to display friendly warnings without crashing the application.", body))
    story.append(Paragraph("<b>Viva Answer:</b> <i>'We extended Exception to create checked exceptions. This forces the UI layer to catch them using try-catch, ensuring that invalid user actions never terminate the program.'</i>", viva_tip))
    story.append(Spacer(1, 8))

    # 4. Collections
    story.append(Paragraph("4. Collections Framework (Lectures 5–8)", section_h1))
    
    col_items = [
        ("ArrayList<OrderItem>", "Used as a dynamic shopping cart in StudentMenu. Allows students to add multiple food items with variable quantities and calculate live subtotals."),
        ("HashMap<Integer, FoodItem>", "Used in CanteenDataManager for O(1) constant-time food item lookup by ID, and Map<String, User> for instant login credential verification."),
        ("PriorityQueue<FoodItem>", "Used in AdminMenu (Option 5) for Low-Stock Alerts. Ordered by FoodItem::getStock ascending so items with lowest remaining stock float to the top."),
        ("Queue<Order> (LinkedList)", "Used in CanteenDataManager as a First-In-First-Out (FIFO) kitchen order pipeline. Newly placed orders are queued for kitchen preparation."),
        ("Iterator<Order>", "Used in StudentMenu (Option 5) to traverse order history safely: while(it.hasNext()) { Order o = it.next(); }.")
    ]
    for name, desc in col_items:
        story.append(Paragraph(f"<b>• {name}:</b> {desc}", body))
    
    story.append(Paragraph("<b>Comparable vs Comparator (Lec 8):</b> <code>FoodItem</code> implements <code>Comparable</code> for natural ordering (price Low to High). In <code>StudentMenu</code>, we also use <code>Comparator.comparingDouble(FoodItem::getPrice).reversed()</code> for custom reverse ordering (High to Low).", body))
    story.append(Spacer(1, 8))

    # 5. Multithreading
    story.append(Paragraph("5. Multithreading & Thread Lifecycle (Lectures 9–12)", section_h1))
    story.append(Paragraph("<b>Thread Creation:</b> In <code>Main.java</code>, a background thread is created using the <code>Runnable</code> interface:<br/>"
                           "<code>Thread kitchenThread = new Thread(new KitchenOrderProcessor(dataManager), \"KitchenThread\");</code>", body))
    story.append(Paragraph("<b>Daemon Thread Concept:</b> <code>kitchenThread.setDaemon(true);</code> marks it as a background helper thread. The Java Virtual Machine automatically shuts down the thread as soon as the user exits the console menu.", body))
    story.append(Paragraph("<b>Thread Lifecycle States Demonstrated:</b><br/>"
                           "1. <b>NEW:</b> When <code>new Thread(...)</code> is instantiated.<br/>"
                           "2. <b>RUNNABLE:</b> After calling <code>kitchenThread.start();</code>.<br/>"
                           "3. <b>TIMED_WAITING:</b> When executing <code>Thread.sleep(10000);</code> (sleeping for 10 seconds).<br/>"
                           "4. <b>TERMINATED:</b> When <code>kitchenThread.interrupt();</code> is invoked during application exit.", body))
    story.append(Spacer(1, 8))

    story.append(PageBreak())

    # 6. Synchronization
    story.append(Paragraph("6. Concurrency & Synchronization (Lectures 13–14)", section_h1))
    story.append(Paragraph("<b>The Concurrency Problem (Race Condition):</b> In a busy campus cafeteria, two students might place orders for the last remaining portion of Masala Dosa at the exact same millisecond. Without synchronization, both threads could read stock = 1, deduct stock, and result in negative inventory.", body))
    story.append(Paragraph("<b>The Solution (Intrinsic Lock):</b> In <code>CanteenDataManager.java</code>, the stock deduction method is declared <code>synchronized</code>:<br/>"
                           "<code>public synchronized boolean deductStock(int foodItemId, int quantity) throws InsufficientStockException</code>", body))
    story.append(Paragraph("<b>How it Works:</b> The <code>synchronized</code> keyword locks the method on the <code>CanteenDataManager</code> instance. Only one thread can enter the critical section at a time, ensuring that stock is read, verified, and updated atomically.", body))
    story.append(Paragraph("<b>Viva Answer:</b> <i>'We kept synchronization simple and clean by synchronizing the deductStock() method. It acts as an intrinsic lock to prevent race conditions during concurrent orders.'</i>", viva_tip))
    story.append(Spacer(1, 8))

    # 7. Persistence
    story.append(Paragraph("7. Database Persistence & File Handling", section_h1))
    story.append(Paragraph("<b>JDBC & PreparedStatement:</b> Prepares SQL queries using parameterized placeholders (<code>?</code>) in DAO classes to prevent SQL injection attacks. Includes complete relational scripts in <code>sql/schema.sql</code>.", body))
    story.append(Paragraph("<b>Smart Standalone Fallback:</b> <code>DBConnection.isAvailable()</code> verifies MySQL connectivity. If MySQL is offline, it activates the In-Memory Collections Mode so the project can be demonstrated anytime without database configuration errors.", body))
    story.append(Paragraph("<b>File Handling (File I/O):</b> In <code>AdminMenu.java</code> (Option 7), the sales report is exported to <code>reports/sales_report.txt</code> using <code>PrintWriter</code> and <code>FileWriter</code> inside a <code>try-with-resources</code> block for automatic resource closing.", body))
    story.append(Spacer(1, 10))

    # Viva Questions Summary Box
    story.append(Paragraph("8. Top 5 Viva Questions Cheat Sheet", section_h1))
    qas = [
        ("Q1: Where did you use Polymorphism?", "In Student.java and Admin.java overriding displayInfo() from abstract User.java."),
        ("Q2: Why use PriorityQueue?", "For low-stock alerts in AdminMenu, ordering items so lowest stock appears first."),
        ("Q3: Why make the kitchen thread a Daemon?", "So it automatically terminates when the user exits without hanging in memory."),
        ("Q4: How did you prevent race conditions?", "By using synchronized deductStock() in CanteenDataManager."),
        ("Q5: How to run the project?", "By running .\\run.ps1 in PowerShell or run.bat in Command Prompt.")
    ]
    for q, a in qas:
        story.append(Paragraph(f"<b>{q}</b>", concept_h2))
        story.append(Paragraph(f"<b>Answer:</b> {a}", body))
        story.append(Spacer(1, 2))

    doc.build(story, canvasmaker=NumberedCanvas)
    print("Concepts PDF successfully generated: " + filename)

if __name__ == "__main__":
    create_concepts_pdf()
