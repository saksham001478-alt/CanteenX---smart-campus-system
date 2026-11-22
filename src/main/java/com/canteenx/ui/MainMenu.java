package com.canteenx.ui;

import com.canteenx.exceptions.InvalidLoginException;
import com.canteenx.model.Admin;
import com.canteenx.model.Student;
import com.canteenx.model.User;
import com.canteenx.service.AuthenticationService;
import com.canteenx.util.InputValidator;
import com.canteenx.util.ReportExporter;

import java.util.Scanner;

/**
 * Main entry menu of the CanteenX application.
 * Handles user registration, login, and navigation to role-specific menus.
 */
public class MainMenu {

    private final Scanner scanner;
    private final AuthenticationService authService;

    public MainMenu(Scanner scanner) {
        this.scanner = scanner;
        this.authService = new AuthenticationService();
    }

    /**
     * Displays the main menu and handles user choices in a loop.
     */
    public void display() {
        boolean running = true;

        while (running) {
            printBanner();
            System.out.println("  1. Student Registration");
            System.out.println("  2. Student Login");
            System.out.println("  3. Administrator Login");
            System.out.println("  4. Exit");
            System.out.println();
            System.out.print("  Enter your choice: ");

            int choice = InputValidator.readIntChoice(scanner);

            switch (choice) {
                case 1:
                    handleStudentRegistration();
                    break;
                case 2:
                    handleStudentLogin();
                    break;
                case 3:
                    handleAdminLogin();
                    break;
                case 4:
                    running = false;
                    break;
                default:
                    System.out.println("\n  [ERROR] Invalid choice. Please enter 1-4.");
            }
        }
    }

    /**
     * Prints the application banner.
     */
    private void printBanner() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             CANTEENX                   ");
        System.out.println("     SMART CAMPUS CANTEEN SYSTEM        ");
        System.out.println("========================================");
        System.out.println();
    }

    /**
     * Handles new student registration.
     */
    private void handleStudentRegistration() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("        STUDENT REGISTRATION            ");
        System.out.println("========================================");
        System.out.println();

        // Collect student ID
        System.out.print("  Student ID (e.g., STU001): ");
        String studentId = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(studentId)) {
            System.out.println("\n  [ERROR] Student ID cannot be empty.");
            return;
        }

        // Collect name
        System.out.print("  Full Name: ");
        String name = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(name)) {
            System.out.println("\n  [ERROR] Name cannot be empty.");
            return;
        }

        // Collect and validate email
        System.out.print("  Email: ");
        String email = scanner.nextLine().trim();
        if (!InputValidator.isValidEmail(email)) {
            System.out.println("\n  [ERROR] Invalid email format.");
            return;
        }

        // Collect password
        System.out.print("  Password: ");
        String password = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(password) || password.length() < 6) {
            System.out.println("\n  [ERROR] Password must be at least 6 characters.");
            return;
        }

        // Collect and validate phone
        System.out.print("  Phone (10 digits): ");
        String phone = scanner.nextLine().trim();
        if (!InputValidator.isValidPhone(phone)) {
            System.out.println("\n  [ERROR] Phone must be exactly 10 digits.");
            return;
        }

        try {
            Student student = authService.registerStudent(studentId, name, email, password, phone);
            System.out.println();
            System.out.println("  [SUCCESS] Registration successful!");
            System.out.println("  Welcome, " + student.getName() + "!");
            System.out.println("  You can now login with your email and password.");
            ReportExporter.logActivity("New student registered: " + name + " (" + email + ")");
        } catch (Exception e) {
            System.out.println("\n  [ERROR] Registration failed: " + e.getMessage());
        }
    }

    /**
     * Handles student login and navigation to student menu.
     */
    private void handleStudentLogin() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("           STUDENT LOGIN                ");
        System.out.println("========================================");
        System.out.println();

        System.out.print("  Email: ");
        String email = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(email)) {
            System.out.println("\n  [ERROR] Email cannot be empty.");
            return;
        }

        System.out.print("  Password: ");
        String password = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(password)) {
            System.out.println("\n  [ERROR] Password cannot be empty.");
            return;
        }

        try {
            User user = authService.login(email, password);
            if (user instanceof Student) {
                Student student = (Student) user;
                System.out.println("\n  [SUCCESS] Welcome back, " + student.getName() + "!");
                ReportExporter.logActivity("Student logged in: " + student.getName());
                StudentMenu studentMenu = new StudentMenu(scanner, student);
                studentMenu.display();
            } else {
                System.out.println("\n  [ERROR] This account is not a student account. Use Admin Login.");
            }
        } catch (InvalidLoginException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  [ERROR] Login failed: " + e.getMessage());
        }
    }

    /**
     * Handles administrator login and navigation to admin menu.
     * Default admin credentials: admin@canteenx.com / admin123
     */
    private void handleAdminLogin() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("         ADMINISTRATOR LOGIN            ");
        System.out.println("========================================");
        System.out.println();

        System.out.print("  Email: ");
        String email = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(email)) {
            System.out.println("\n  [ERROR] Email cannot be empty.");
            return;
        }

        System.out.print("  Password: ");
        String password = scanner.nextLine().trim();
        if (!InputValidator.isNonEmpty(password)) {
            System.out.println("\n  [ERROR] Password cannot be empty.");
            return;
        }

        try {
            User user = authService.login(email, password);
            if (user instanceof Admin) {
                Admin admin = (Admin) user;
                System.out.println("\n  [SUCCESS] Welcome, " + admin.getName() + "!");
                ReportExporter.logActivity("Admin logged in: " + admin.getName());
                AdminMenu adminMenu = new AdminMenu(scanner, admin);
                adminMenu.display();
            } else {
                System.out.println("\n  [ERROR] This account is not an administrator account. Use Student Login.");
            }
        } catch (InvalidLoginException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  [ERROR] Login failed: " + e.getMessage());
        }
    }
}
