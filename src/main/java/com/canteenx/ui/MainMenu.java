package com.canteenx.ui;

import java.util.Scanner;

import com.canteenx.database.CanteenDataManager;
import com.canteenx.exceptions.InvalidLoginException;
import com.canteenx.model.Admin;
import com.canteenx.model.Student;
import com.canteenx.model.User;
import com.canteenx.util.InputValidator;

/**
 * Main console menu for CanteenX.
 * Easy to navigate, menu-driven interface with Scanner.
 */
public class MainMenu {

    private final Scanner scanner;
    private final CanteenDataManager dataManager;

    public MainMenu(Scanner scanner) {
        this.scanner = scanner;
        this.dataManager = CanteenDataManager.getInstance();
    }

    public void display() {
        boolean running = true;

        while (running) {
            printBanner();
            System.out.println("  1. Student Registration");
            System.out.println("  2. Student Login");
            System.out.println("  3. Administrator Login");
            System.out.println("  4. Exit");
            System.out.println();
            System.out.print("  Enter choice (1-4): ");

            int choice = InputValidator.readIntChoice(scanner);

            switch (choice) {
                case 1:
                    handleRegistration();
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
                    System.out.println("\n  [ERROR] Invalid option. Please enter 1, 2, 3, or 4.");
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("               CANTEENX                 ");
        System.out.println("     Smart Campus Canteen System        ");
        System.out.println("========================================");
    }

    private void handleRegistration() {
        System.out.println("\n--- Student Registration ---");

        System.out.print("  Student ID (e.g. STU105): ");
        String id = scanner.nextLine().trim();

        System.out.print("  Full Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("  Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("  Password: ");
        String pass = scanner.nextLine().trim();

        System.out.print("  Phone Number (10 digits): ");
        String phone = scanner.nextLine().trim();

        if (id.isEmpty() || name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            System.out.println("\n  [ERROR] All fields are required.");
            return;
        }

        try {
            Student s = dataManager.registerStudent(id, name, email, pass, phone);
            System.out.println("\n  [SUCCESS] Registered successfully!");
            System.out.println("  Welcome, " + s.getName() + "! You can now log in using Option 2.");
        } catch (Exception e) {
            System.out.println("\n  [ERROR] Registration failed: " + e.getMessage());
        }
    }

    private void handleStudentLogin() {
        System.out.println("\n--- Student Login ---");
        System.out.print("  Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("  Password: ");
        String pass = scanner.nextLine().trim();

        try {
            User user = dataManager.login(email, pass);
            if (user instanceof Student) {
                Student s = (Student) user;
                System.out.println("\n  [SUCCESS] Welcome, " + s.getName() + "!");
                new StudentMenu(scanner, s).display();
            } else {
                System.out.println("\n  [ERROR] That is an Admin account. Please use Option 3.");
            }
        } catch (InvalidLoginException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
    }

    private void handleAdminLogin() {
        System.out.println("\n--- Administrator Login ---");
        System.out.print("  Email (default: admin@canteenx.com): ");
        String email = scanner.nextLine().trim();
        System.out.print("  Password (default: admin123): ");
        String pass = scanner.nextLine().trim();

        try {
            User user = dataManager.login(email, pass);
            if (user instanceof Admin) {
                Admin a = (Admin) user;
                System.out.println("\n  [SUCCESS] Welcome, " + a.getName() + "!");
                new AdminMenu(scanner, a).display();
            } else {
                System.out.println("\n  [ERROR] That is a Student account. Please use Option 2.");
            }
        } catch (InvalidLoginException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
    }
}
