import os
from PIL import Image, ImageDraw, ImageFont

def get_font(size, bold=False):
    font_path = "C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf"
    if not os.path.exists(font_path):
        font_path = "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf"
    try:
        return ImageFont.truetype(font_path, size)
    except:
        return ImageFont.load_default()

def draw_header(draw, title, subtitle, tag="CHITKARA UNIVERSITY - 25CSE0202"):
    # Dark blue-navy banner
    draw.rectangle([0, 0, 1280, 110], fill="#0F172A")
    draw.text((40, 20), title, font=get_font(32, bold=True), fill="#38BDF8")
    draw.text((40, 65), subtitle, font=get_font(18), fill="#94A3B8")
    # Tag pill
    draw.rounded_rectangle([920, 35, 1240, 75], radius=8, fill="#1E293B", outline="#38BDF8", width=1)
    draw.text((940, 45), tag, font=get_font(14, bold=True), fill="#38BDF8")

def draw_card(draw, x, y, w, h, title, items, bg="#FFFFFF", border="#E2E8F0", title_color="#0F172A"):
    draw.rounded_rectangle([x, y, x + w, y + h], radius=12, fill=bg, outline=border, width=2)
    # Title bar
    draw.text((x + 20, y + 16), title, font=get_font(19, bold=True), fill=title_color)
    draw.line([x + 20, y + 48, x + w - 20, y + 48], fill=border, width=1)
    
    curr_y = y + 60
    for bullet, desc in items:
        draw.text((x + 20, curr_y), "• " + bullet, font=get_font(15, bold=True), fill="#1E293B")
        lines = desc.split("\n")
        curr_y += 22
        for line in lines:
            draw.text((x + 35, curr_y), line, font=get_font(14), fill="#475569")
            curr_y += 20
        curr_y += 8

os.makedirs("f:/Canteenx/docs", exist_ok=True)

# ==============================================================================
# SLIDE 1: SYSTEM OVERVIEW & WORKFLOW
# ==============================================================================
img1 = Image.new("RGB", (1280, 800), "#F8FAFC")
d1 = ImageDraw.Draw(img1)
draw_header(d1, "CanteenX: Smart Campus Canteen Management", "System Architecture & End-to-End Workflow | Evaluation 1")

# Row 1: Student Role & Admin Role
card1_items = [
    ("Account Registration & Login", "Students create accounts; password authenticated cleanly."),
    ("Menu Browsing & Search", "Filter by categories (Breakfast, Lunch, Snacks, Beverages); sort by price."),
    ("Multi-Item Cart & Checkout", "Dynamic cart calculates subtotals; verifies inventory before order."),
    ("Token Generation & Tracking", "Unique token generated (e.g., CX-88321); track order status.")
]
draw_card(d1, 40, 130, 580, 310, "1. Student Module (Self-Service)", card1_items, title_color="#0284C7")

card2_items = [
    ("Real-Time Dashboard", "Live overview of total orders, revenue collected, and active items."),
    ("Inventory & Low-Stock Alerts", "Monitor item quantities; prioritize critical low-stock items."),
    ("Order Lifecycle Management", "Update order status: PLACED -> PREPARING -> READY -> COMPLETED."),
    ("Sales Reporting & File Export", "Generate revenue summaries and export reports to reports/sales_report.txt.")
]
draw_card(d1, 660, 130, 580, 310, "2. Administrator Module", card2_items, title_color="#0D9488")

# Row 2: Workflow & Dual-Mode Execution
card3_items = [
    ("Step 1: Browse & Cart", "Student selects food items -> added to ArrayList cart."),
    ("Step 2: Atomic Verification", "Stock deducted in synchronized block -> prevents race conditions."),
    ("Step 3: Token Generation", "Unique token CX-xxxxx generated -> order pushed to kitchen Queue."),
    ("Step 4: Background Preparation", "Daemon thread simulates kitchen staff preparing meals concurrently.")
]
draw_card(d1, 40, 460, 580, 300, "3. System Workflow (Step-by-Step)", card3_items, title_color="#7C3AED")

card4_items = [
    ("Dual-Mode Storage System", "If MySQL is connected: Uses MySQL via JDBC PreparedStatement.\nIf MySQL is offline: Uses built-in in-memory collections."),
    ("100% Reliable for Evaluation", "Runs out-of-the-box on any student laptop without setup errors."),
    ("Default Credentials", "Admin: admin@canteenx.com / admin123\nStudent: rahul@canteenx.com / password123")
]
draw_card(d1, 660, 460, 580, 300, "4. Technology & Execution Mode", card4_items, title_color="#EA580C")

img1.save("f:/Canteenx/docs/photo_1_system_overview.png")

# ==============================================================================
# SLIDE 2: OOP CONCEPTS & DESIGN PATTERNS
# ==============================================================================
img2 = Image.new("RGB", (1280, 800), "#F8FAFC")
d2 = ImageDraw.Draw(img2)
draw_header(d2, "Core Java & OOP Concepts in Working Code", "Classes, Inheritance, Polymorphism, Encapsulation & Exceptions")

oop1 = [
    ("Abstract Class (User.java)", "User cannot be instantiated directly; defines abstract method displayInfo().\nPrevents incomplete, role-less accounts from existing."),
    ("Subclasses (Student & Admin)", "Student and Admin extend User; inherit id, name, email, and phone.\nDemonstrates code reuse and hierarchical object modeling."),
    ("super() and this() Keywords", "Student constructor calls super(id, name, email, ...) to initialize parent.\nthis.studentId = studentId resolves variable shadowing.")
]
draw_card(d2, 40, 130, 580, 310, "1. Inheritance & Abstraction", oop1, title_color="#2563EB")

oop2 = [
    ("Private Fields & Encapsulation", "Variables (price, stock, password) marked private.\nProtected against unauthorized tampering; accessed via public getters/setters."),
    ("Method Overriding (@Override)", "Subclasses override displayInfo() to output role-specific details.\nOverrides Object.toString() for clear debugging outputs."),
    ("Polymorphic Execution", "User reference can point to Student or Admin object at runtime.")
]
draw_card(d2, 660, 130, 580, 310, "2. Encapsulation & Polymorphism", oop2, title_color="#059669")

oop3 = [
    ("Comparable<FoodItem> Interface", "FoodItem implements Comparable<FoodItem> with compareTo().\nDefines natural sorting order: sorts food items by price (Low to High)."),
    ("Comparator vs Comparable", "Collections.sort(items) uses Comparable (natural order).\nitems.sort(Comparator.comparingDouble(...).reversed()) sorts High to Low.")
]
draw_card(d2, 40, 460, 580, 300, "3. Interfaces & Sorting (Lec 1 & 8)", oop3, title_color="#D97706")

oop4 = [
    ("InvalidLoginException", "Custom checked exception thrown when credentials don't match.\nCaught in MainMenu; displays friendly error message without crashing."),
    ("InsufficientStockException", "Thrown when ordered quantity exceeds current inventory.\nOrder is safely rejected; stock integrity remains intact."),
    ("try-catch-finally Blocks", "Protects Scanner I/O, database transactions, and file writing.")
]
draw_card(d2, 660, 460, 580, 300, "4. Exception Handling (Lec 3-4)", oop4, title_color="#DC2626")

img2.save("f:/Canteenx/docs/photo_2_oop_concepts.png")

# ==============================================================================
# SLIDE 3: COLLECTIONS, MULTITHREADING & PERSISTENCE
# ==============================================================================
img3 = Image.new("RGB", (1280, 800), "#F8FAFC")
d3 = ImageDraw.Draw(img3)
draw_header(d3, "Collections, Concurrency & File Persistence", "Lectures 5 to 14: Data Structures, Threads & Synchronization")

col1 = [
    ("ArrayList (Cart Items)", "Dynamic list storing OrderItem objects inside a student's cart.\nAllows adding multiple meals with flexible quantities."),
    ("HashMap (Fast Food Lookup)", "Map<Integer, FoodItem> provides O(1) instantaneous item retrieval by ID.\nMap<String, User> provides instant email-to-user authentication lookup."),
    ("Iterator (History Traversal)", "Iterator<Order> it = history.iterator() safely traverses past orders.")
]
draw_card(d3, 40, 130, 580, 310, "1. Core Collections (Lec 5-7)", col1, title_color="#4F46E5")

col2 = [
    ("PriorityQueue (Low-Stock Alerts)", "PriorityQueue<FoodItem> ordered by FoodItem::getStock.\nCritical low-stock items float to the very top of the administrator queue."),
    ("Queue / LinkedList (Kitchen Queue)", "Queue<Order> holds pending orders in First-In-First-Out (FIFO) order.\nSimulates real-world canteen kitchen meal preparation order.")
]
draw_card(d3, 660, 130, 580, 310, "2. Advanced Collections (Lec 6-7)", col2, title_color="#0891B2")

col3 = [
    ("Daemon Thread (KitchenOrderProcessor)", "Background Thread running concurrent Runnable task in Main.java.\nkitchenThread.setDaemon(true) automatically terminates on exit."),
    ("Thread Lifecycle States", "NEW (created) -> RUNNABLE (start()) -> TIMED_WAITING (sleep(10000))\n-> TERMINATED (on interrupt)."),
    ("Simulated Background Workflow", "Pulls orders from queue every 10s and updates PLACED -> PREPARING.")
]
draw_card(d3, 40, 460, 580, 300, "3. Multithreading (Lec 9-12)", col3, title_color="#16A34A")

col4 = [
    ("synchronized deductStock() (Lec 13-14)", "Marked synchronized to act as an intrinsic lock.\nEnsures simultaneous student orders cannot deduct the same stock simultaneously."),
    ("File I/O (FileWriter & PrintWriter)", "Exports sales summary report to reports/sales_report.txt.\nUses try-with-resources for clean, leak-free file handling."),
    ("JDBC PreparedStatement", "Prepared SQL queries in DAO layer prevent SQL injection attacks.")
]
draw_card(d3, 660, 460, 580, 300, "4. Synchronization & File I/O", col4, title_color="#B45309")

img3.save("f:/Canteenx/docs/photo_3_collections_threads.png")

# ==============================================================================
# SLIDE 4: VIVA CHEAT SHEET & QUICK ANSWERS
# ==============================================================================
img4 = Image.new("RGB", (1280, 800), "#F8FAFC")
d4 = ImageDraw.Draw(img4)
draw_header(d4, "Evaluation 1 Viva Cheat Sheet & Top Questions", "Exact 1-to-2 Sentence Answers for Full 25 Marks")

viva1 = [
    ("Q: Why make User an abstract class?", "Because every user is either a Student or Admin. Making User abstract prevents\ncreating generic, empty accounts while sharing common properties."),
    ("Q: Difference between Comparable & Comparator?", "FoodItem implements Comparable for natural sorting (price Low to High).\nComparator.comparingDouble().reversed() is used for custom sorting (High to Low)."),
    ("Q: Why use PriorityQueue for low-stock alerts?", "PriorityQueue orders items by stock ascending, so items with the lowest stock\nimmediately appear first for urgent restocking.")
]
draw_card(d4, 40, 130, 580, 310, "Top Viva Q&A (Part 1)", viva1, title_color="#1E40AF")

viva2 = [
    ("Q: Why is the kitchen thread marked as Daemon?", "A daemon thread is a background helper thread. By calling setDaemon(true),\nthe JVM automatically closes the thread when the user exits the console menu."),
    ("Q: How did you implement Synchronization (Lec 13-14)?", "In CanteenDataManager, deductStock() is marked synchronized. This locks the\nmethod so multiple simultaneous orders cannot cause race conditions."),
    ("Q: What happens if MySQL is offline during evaluation?", "CanteenDataManager has a smart fallback: if MySQL is offline, it seamlessly runs\nin-memory using Java Collections so it never crashes during viva!")
]
draw_card(d4, 660, 130, 580, 310, "Top Viva Q&A (Part 2)", viva2, title_color="#065F46")

viva3 = [
    ("Q: What custom exceptions did you create?", "InvalidLoginException (thrown on wrong password) and InsufficientStockException\n(thrown when requested food quantity exceeds available stock)."),
    ("Q: Where did you use File Handling?", "In AdminMenu (Option 7), exporting sales reports to reports/sales_report.txt\nusing PrintWriter and FileWriter with try-with-resources.")
]
draw_card(d4, 40, 460, 580, 300, "Top Viva Q&A (Part 3)", viva3, title_color="#9333EA")

viva4 = [
    ("How to Run in 2 Seconds:", "Open PowerShell in f:\\Canteenx and type: .\\run.ps1\n(Or double-click run.bat in Windows Explorer)"),
    ("Default Credentials:", "Admin: admin@canteenx.com / admin123\nStudent: rahul@canteenx.com / password123"),
    ("Score Evaluation:", "Covers all 5 rubric components: Problem Statement (3), Objectives (2),\nDesign & Prototype (9), Course Concepts (6), Code Quality & Docs (5).")
]
draw_card(d4, 660, 460, 580, 300, "How to Run & Credentials", viva4, title_color="#C2410C")

img4.save("f:/Canteenx/docs/photo_4_viva_cheatsheet.png")

print("All 4 slides successfully generated in f:/Canteenx/docs/")
