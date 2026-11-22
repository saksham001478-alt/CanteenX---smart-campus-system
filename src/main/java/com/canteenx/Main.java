package com.canteenx;

import com.canteenx.database.CanteenDataManager;
import com.canteenx.database.DBConnection;
import com.canteenx.model.Order;
import com.canteenx.ui.MainMenu;

import java.util.Queue;
import java.util.Scanner;

/**
 * Main application entry point for CanteenX:
 * Smart Campus Canteen Ordering and Inventory Management System.
 *
 * Programming in Java (25CSE0202) - Chitkara University
 * Evaluation 1 Project.
 *
 * Demonstrates:
 * - Multithreading (Lec 9-12): Background Kitchen Order Processing Daemon Thread
 *   using Thread, Runnable, start(), run(), sleep(), and interrupt()
 * - Concurrency & Synchronization (Lec 13-14): synchronized stock deduction in CanteenDataManager
 * - Collections Framework (Lec 5-8): ArrayList, HashMap, PriorityQueue, Queue, Iterator
 * - Exception Handling (Lec 3-4): Custom exceptions, try-catch-finally
 * - OOP Concepts (Lec 1): Inheritance, Polymorphism, Encapsulation, Abstraction, Interfaces
 * - File I/O: Exporting reports to disk
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("          WELCOME TO CANTEENX SMART CAMPUS SYSTEM           ");
        System.out.println("    Automated Canteen Ordering & Inventory Management       ");
        System.out.println("============================================================");

        // Initialize Data Manager (checks MySQL, loads sample items if offline)
        CanteenDataManager dataManager = CanteenDataManager.getInstance();

        // -------------------------------------------------------------
        // Multithreading Demonstration (Lectures 9-12)
        // Background Kitchen Processor Thread that simulates kitchen staff
        // preparing placed orders in real-time.
        // -------------------------------------------------------------
        Thread kitchenThread = new Thread(new KitchenOrderProcessor(dataManager), "KitchenThread");
        kitchenThread.setDaemon(true); // Daemon thread exits when main user interaction stops
        kitchenThread.start();         // Changes state from NEW to RUNNABLE

        // User Console Interface using Scanner
        Scanner scanner = new Scanner(System.in);
        try {
            MainMenu mainMenu = new MainMenu(scanner);
            mainMenu.display();
        } catch (Exception e) {
            System.err.println("\n[ERROR] An unexpected issue occurred: " + e.getMessage());
        } finally {
            // Graceful cleanup
            if (kitchenThread.isAlive()) {
                kitchenThread.interrupt(); // Changes state to TERMINATED
            }
            DBConnection.closeConnection();
            scanner.close();

            System.out.println("\n============================================================");
            System.out.println("  CanteenX closed successfully. Have a great day!");
            System.out.println("============================================================");
        }
    }

    /**
     * Runnable task that processes orders in the background.
     * Demonstrates: Runnable interface, run(), sleep(), and thread life cycle.
     */
    private static class KitchenOrderProcessor implements Runnable {

        private final CanteenDataManager dataManager;

        public KitchenOrderProcessor(CanteenDataManager dataManager) {
            this.dataManager = dataManager;
        }

        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Check every 10 seconds (TIMED_WAITING state)
                    Thread.sleep(10000);

                    Queue<Order> queue = dataManager.getKitchenQueue();
                    if (!queue.isEmpty()) {
                        Order current = queue.poll();
                        if (current != null && "PLACED".equalsIgnoreCase(current.getStatus())) {
                            current.setStatus("PREPARING");
                        }
                    }
                }
            } catch (InterruptedException e) {
                // Thread interrupted on shutdown
                Thread.currentThread().interrupt();
            }
        }
    }
}
