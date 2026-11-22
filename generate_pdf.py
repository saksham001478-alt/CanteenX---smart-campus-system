import os
import sys
from reportlab.lib.pagesizes import letter, A4
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, Image, PageBreak, KeepTogether, HRFlowable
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
        self.setFont("Helvetica", 8)
        self.setFillColor(colors.HexColor("#64748B"))
        
        # Header (on pages after cover)
        if self._pageNumber > 1:
            self.drawString(54, 11 * 72 - 36, "CanteenX - Smart Campus Canteen Management System | Evaluation 1")
            self.setStrokeColor(colors.HexColor("#CBD5E1"))
            self.setLineWidth(0.5)
            self.line(54, 11 * 72 - 42, 8.5 * 72 - 54, 11 * 72 - 42)
            
        # Footer
        footer_text = f"Programming in Java (25CSE0202) | Page {self._pageNumber} of {page_count}"
        self.drawRightString(8.5 * 72 - 54, 30, footer_text)
        self.drawString(54, 30, "Chitkara University - Academic Evaluation Report")
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.5)
        self.line(54, 42, 8.5 * 72 - 54, 42)
        self.restoreState()

def build_pdf(filename="f:/Canteenx/CanteenX_Project_Report.pdf"):
    doc = SimpleDocTemplate(
        filename,
        pagesize=letter,
        leftMargin=54,
        rightMargin=54,
        topMargin=54,
        bottomMargin=54
    )
    
    styles = getSampleStyleSheet()
    
    # Custom styles
    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Heading1'],
        fontName='Helvetica-Bold',
        fontSize=24,
        leading=28,
        textColor=colors.HexColor("#0F172A"),
        spaceAfter=6
    )
    
    subtitle_style = ParagraphStyle(
        'DocSubtitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=12,
        leading=16,
        textColor=colors.HexColor("#475569"),
        spaceAfter=15
    )
    
    h1_style = ParagraphStyle(
        'Heading1_Custom',
        parent=styles['Heading1'],
        fontName='Helvetica-Bold',
        fontSize=16,
        leading=20,
        textColor=colors.HexColor("#1E3A8A"),
        spaceBefore=14,
        spaceAfter=8,
        keepWithNext=True
    )
    
    h2_style = ParagraphStyle(
        'Heading2_Custom',
        parent=styles['Heading2'],
        fontName='Helvetica-Bold',
        fontSize=12,
        leading=16,
        textColor=colors.HexColor("#0369A1"),
        spaceBefore=10,
        spaceAfter=4,
        keepWithNext=True
    )
    
    body_style = ParagraphStyle(
        'Body_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9.5,
        leading=14,
        textColor=colors.HexColor("#334155"),
        spaceAfter=6
    )
    
    body_bold = ParagraphStyle(
        'Body_Bold',
        parent=body_style,
        fontName='Helvetica-Bold'
    )
    
    table_cell = ParagraphStyle(
        'TableCell',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8.5,
        leading=11,
        textColor=colors.HexColor("#1E293B")
    )
    
    table_header = ParagraphStyle(
        'TableHeader',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=8.5,
        leading=11,
        textColor=colors.white
    )

    story = []
    
    # --------------------------------------------------------------------------
    # COVER / HEADER BANNER
    # --------------------------------------------------------------------------
    story.append(Paragraph("CanteenX: Smart Campus Canteen System", title_style))
    story.append(Paragraph("<b>Course:</b> Programming in Java (25CSE0202) | <b>Chitkara University</b><br/>"
                           "<b>Evaluation:</b> Continuous Evaluation 1 (Lectures 1–14 | Total: 25 Marks)<br/>"
                           "<b>Technology:</b> Java (JDK 17+), MySQL, JDBC, Scanner Console Interface", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.5, color=colors.HexColor("#2563EB"), spaceAfter=14))
    
    # --------------------------------------------------------------------------
    # EVALUATION RUBRIC TABLE
    # --------------------------------------------------------------------------
    story.append(Paragraph("Academic Evaluation Rubric (25 Marks)", h1_style))
    rubric_data = [
        [Paragraph("No", table_header), Paragraph("Evaluation Component", table_header), Paragraph("Marks", table_header), Paragraph("What is Evaluated", table_header), Paragraph("Status", table_header)],
        [Paragraph("1", table_cell), Paragraph("Problem Statement", table_cell), Paragraph("3", table_cell), Paragraph("Identified canteen bottlenecks: counter congestion, stockouts, unrecorded food waste.", table_cell), Paragraph("100% Complete", table_cell)],
        [Paragraph("2", table_cell), Paragraph("Project Objectives & Scope", table_cell), Paragraph("2", table_cell), Paragraph("Role-based workflows for Students (menu, cart, token) & Admin (inventory, status, reports).", table_cell), Paragraph("100% Complete", table_cell)],
        [Paragraph("3", table_cell), Paragraph("Project Design & Prototype", table_cell), Paragraph("9", table_cell), Paragraph("3-tier architecture (Model-DAO-Service-UI), normalized MySQL schema, and working prototype.", table_cell), Paragraph("100% Complete", table_cell)],
        [Paragraph("4", table_cell), Paragraph("Course Concepts Integration", table_cell), Paragraph("6", table_cell), Paragraph("OOP, Collections, Exceptions, Threads, Synchronization, JDBC, and File I/O.", table_cell), Paragraph("100% Complete", table_cell)],
        [Paragraph("5", table_cell), Paragraph("Code Quality & Documentation", table_cell), Paragraph("5", table_cell), Paragraph("Clean package structure, input validation loops, Javadoc, and comprehensive Viva guide.", table_cell), Paragraph("100% Complete", table_cell)],
    ]
    t_rubric = Table(rubric_data, colWidths=[24, 110, 36, 240, 80])
    t_rubric.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#1E3A8A")),
        ('ALIGN', (0,0), (-1,-1), 'LEFT'),
        ('VALIGN', (0,0), (-1,-1), 'TOP'),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor("#CBD5E1")),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor("#F8FAFC")]),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
    ]))
    story.append(t_rubric)
    story.append(Spacer(1, 14))

    # --------------------------------------------------------------------------
    # VISUAL INFOGRAPHIC SLIDES EMBEDDED
    # --------------------------------------------------------------------------
    story.append(Paragraph("Visual Project Architecture & Concept Slides", h1_style))
    story.append(Paragraph("The following visual infographics summarize the end-to-end architecture, OOP concepts, collections, concurrency, and viva answers:", body_style))
    
    slide_width = 500
    slide_height = 500 * (800 / 1280)
    
    if os.path.exists("f:/Canteenx/docs/photo_1_system_overview.png"):
        story.append(Image("f:/Canteenx/docs/photo_1_system_overview.png", width=slide_width, height=slide_height))
        story.append(Spacer(1, 10))
    
    story.append(PageBreak())
    
    if os.path.exists("f:/Canteenx/docs/photo_2_oop_concepts.png"):
        story.append(Paragraph("Object-Oriented Programming (OOP) Foundations", h1_style))
        story.append(Image("f:/Canteenx/docs/photo_2_oop_concepts.png", width=slide_width, height=slide_height))
        story.append(Spacer(1, 12))
        
    if os.path.exists("f:/Canteenx/docs/photo_3_collections_threads.png"):
        story.append(Paragraph("Collections Framework & Multithreading", h1_style))
        story.append(Image("f:/Canteenx/docs/photo_3_collections_threads.png", width=slide_width, height=slide_height))
        story.append(Spacer(1, 12))

    story.append(PageBreak())

    if os.path.exists("f:/Canteenx/docs/photo_4_viva_cheatsheet.png"):
        story.append(Paragraph("Viva Examination Reference Card", h1_style))
        story.append(Image("f:/Canteenx/docs/photo_4_viva_cheatsheet.png", width=slide_width, height=slide_height))
        story.append(Spacer(1, 14))

    # --------------------------------------------------------------------------
    # SYLLABUS INTEGRATION TABLE
    # --------------------------------------------------------------------------
    story.append(Paragraph("Syllabus Mapping (Lectures 1–14 Integration)", h1_style))
    
    syll_data = [
        [Paragraph("Lecture", table_header), Paragraph("Syllabus Topic", table_header), Paragraph("Implementation in CanteenX", table_header)],
        [Paragraph("Lec 1", table_cell), Paragraph("OOP Revisit, Classes, Inheritance, Abstraction", table_cell), Paragraph("<b>User</b> is an abstract class extended by <b>Student</b> and <b>Admin</b>. Uses <b>super()</b> and <b>this</b>.", table_cell)],
        [Paragraph("Lec 1", table_cell), Paragraph("Interfaces & Comparable", table_cell), Paragraph("<b>FoodItem</b> implements <b>Comparable&lt;FoodItem&gt;</b> for natural sorting by price.", table_cell)],
        [Paragraph("Lec 2", table_cell), Paragraph("String Manipulation & Wrapper Classes", table_cell), Paragraph("<b>InputValidator</b> uses regex for email/phone. Safe parsing with <b>Integer.parseInt</b>.", table_cell)],
        [Paragraph("Lec 3-4", table_cell), Paragraph("Custom Exceptions & Propagation", table_cell), Paragraph("<b>InvalidLoginException</b> & <b>InsufficientStockException</b> handle business logic errors.", table_cell)],
        [Paragraph("Lec 5", table_cell), Paragraph("Collections: ArrayList & Set", table_cell), Paragraph("<b>ArrayList&lt;OrderItem&gt;</b> used for dynamic shopping cart.", table_cell)],
        [Paragraph("Lec 6-7", table_cell), Paragraph("Collections: HashMap, Queue, PriorityQueue", table_cell), Paragraph("<b>HashMap</b> for food lookup. <b>Queue</b> (LinkedList) for kitchen orders. <b>PriorityQueue</b> for low stock.", table_cell)],
        [Paragraph("Lec 6-7", table_cell), Paragraph("Iterators", table_cell), Paragraph("<b>Iterator&lt;Order&gt;</b> safely traverses order history in StudentMenu.", table_cell)],
        [Paragraph("Lec 8", table_cell), Paragraph("Comparable vs Comparator", table_cell), Paragraph("Natural order with <b>Comparable</b>; reverse sort with <b>Comparator.comparingDouble().reversed()</b>.", table_cell)],
        [Paragraph("Lec 9-12", table_cell), Paragraph("Multithreading & Daemon Threads", table_cell), Paragraph("<b>KitchenOrderProcessor</b> runs background Daemon Thread with <b>Thread.sleep()</b>.", table_cell)],
        [Paragraph("Lec 13-14", table_cell), Paragraph("Concurrency & Synchronization", table_cell), Paragraph("<b>synchronized deductStock()</b> acts as intrinsic lock to prevent race conditions.", table_cell)],
        [Paragraph("Persistence", table_cell), Paragraph("JDBC & File Handling", table_cell), Paragraph("JDBC with <b>PreparedStatement</b>, plus sales report export to <b>reports/sales_report.txt</b>.", table_cell)],
    ]
    t_syll = Table(syll_data, colWidths=[55, 145, 290])
    t_syll.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#0369A1")),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor("#CBD5E1")),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor("#F8FAFC")]),
        ('TOPPADDING', (0,0), (-1,-1), 4),
        ('BOTTOMPADDING', (0,0), (-1,-1), 4),
        ('VALIGN', (0,0), (-1,-1), 'TOP'),
    ]))
    story.append(t_syll)
    
    story.append(PageBreak())

    # --------------------------------------------------------------------------
    # FILE BY FILE WALKTHROUGH
    # --------------------------------------------------------------------------
    story.append(Paragraph("Complete File-by-File Technical Walkthrough", h1_style))
    story.append(Paragraph("Here is the architectural responsibility of every source file in the project:", body_style))
    
    files_info = [
        ("1. User.java (Abstract Class)", "Located in com.canteenx.model. Abstract base class with private fields (id, name, email, password, phone, role), constructor chaining using this, public getters/setters (encapsulation), and abstract method displayInfo()."),
        ("2. Student.java & Admin.java (Inheritance)", "Subclasses of User. Call super(...) in constructors to initialize parent attributes. Override displayInfo() with role-specific formatted banners."),
        ("3. FoodItem.java (Comparable)", "Encapsulated food model with price, category, and stock. Implements Comparable<FoodItem> by defining compareTo() to compare prices for natural ordering."),
        ("4. Order.java & OrderItem.java", "Order stores unique token (e.g. CX-88321), status, and an ArrayList<OrderItem> items. OrderItem calculates subtotal = price * quantity inside constructor."),
        ("5. DBConnection.java (Singleton JDBC)", "Singleton JDBC manager loading credentials from db.properties. Contains isAvailable() check to seamlessly activate Standalone Mode if MySQL is offline."),
        ("6. CanteenDataManager.java (Data & Concurrency Manager)", "Central manager for all data. Uses HashMap for O(1) food lookup, Queue<Order> for kitchen pipeline, and synchronized deductStock() to prevent simultaneous order race conditions."),
        ("7. InvalidLoginException & InsufficientStockException", "Custom checked exceptions extending Exception. Caught gracefully in menus so application never crashes on invalid input."),
        ("8. MainMenu.java", "Clean console menu handling registration, student login, admin login, and exit with safe Scanner parsing via InputValidator."),
        ("9. StudentMenu.java", "Student self-service menu for menu browsing, keyword search, price sorting, multi-item cart management, order token generation, and Iterator history traversal."),
        ("10. AdminMenu.java", "Executive dashboard, catalog additions, stock replenishment, PriorityQueue low-stock alerts, order status updates, and sales report file export."),
        ("11. Main.java (Multithreading)", "Boots the application and spawns a background Daemon Thread (KitchenOrderProcessor) that simulates meal preparation using Thread.sleep(10000).")
    ]
    
    for title, desc in files_info:
        story.append(Paragraph(f"<b>{title}</b>", h2_style))
        story.append(Paragraph(desc, body_style))
        story.append(Spacer(1, 4))
        
    story.append(PageBreak())

    # --------------------------------------------------------------------------
    # TOP VIVA QUESTIONS & ANSWERS
    # --------------------------------------------------------------------------
    story.append(Paragraph("Top 10 Viva Examination Questions & Answers", h1_style))
    
    viva_qa = [
        ("Q1: Why did you make User an abstract class?",
         "Because in our canteen system, every user is either a Student or an Administrator. Making User abstract prevents creating an empty, role-less user while enabling code reuse of common fields (name, email, phone)."),
        ("Q2: What is the difference between Comparable and Comparator in your project?",
         "In FoodItem.java, we implemented Comparable<FoodItem> to provide natural sorting by price (Low to High). In StudentMenu.java, we used Comparator.comparingDouble(FoodItem::getPrice).reversed() for custom sorting (High to Low)."),
        ("Q3: Why did you use PriorityQueue?",
         "In AdminMenu, we used a PriorityQueue ordered by FoodItem::getStock for Low-Stock Alerts. Items with the lowest stock (most urgent) automatically float to the top of the queue for immediate replenishment."),
        ("Q4: Why is your kitchen thread marked as a Daemon thread?",
         "A daemon thread is a background service thread. By calling setDaemon(true), the JVM automatically shuts it down when the user exits the console menu, preventing orphaned processes in memory."),
        ("Q5: How did you implement Synchronization (Lectures 13-14)?",
         "In CanteenDataManager.java, deductStock() is marked synchronized. This acts as an intrinsic lock so two simultaneous order requests cannot read and deduct the same inventory count at the exact same millisecond, preventing race conditions."),
        ("Q6: What happens if MySQL is not running during evaluation?",
         "Our CanteenDataManager includes a smart fallback: if MySQL is offline, it seamlessly runs in-memory using pre-loaded Java Collections (HashMap, ArrayList, Queue). All features work instantly with zero setup required."),
        ("Q7: Why did you use Iterator instead of a regular for-loop?",
         "In StudentMenu under Order History, we used Iterator<Order> to demonstrate standard Java iterator traversal without exposing the internal collection structure."),
        ("Q8: Where is File Handling used?",
         "In AdminMenu (Option 7), the administrator exports the sales and revenue report to reports/sales_report.txt using PrintWriter and FileWriter within a try-with-resources block.")
    ]
    
    for q, a in viva_qa:
        story.append(Paragraph(f"<b>{q}</b>", h2_style))
        story.append(Paragraph(f"<b>Answer:</b> {a}", body_style))
        story.append(Spacer(1, 6))

    # Build the document
    doc.build(story, canvasmaker=NumberedCanvas)
    print("PDF build successful: " + filename)

if __name__ == "__main__":
    build_pdf()
