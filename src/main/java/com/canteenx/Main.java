package com.canteenx;

import com.canteenx.database.DBConnection;
import com.canteenx.ui.MainMenu;
import com.canteenx.util.ReportExporter;

import java.util.Scanner;

/**
 * Main application entry point for CanteenX:
 * Smart Campus Canteen Ordering and Inventory Management System.
 *
 * Course: Programming in Java (25CSE0202) - Chitkara University
 * Evaluation 1 Project.
 *
 * Demonstrates:
 * - Multithreading & Runnable (Lectures 9-12): Daemon monitor thread
 * - Thread lifecycle (NEW, RUNNABLE, TIMED_WAITING, TERMINATED)
 * - Thread safety & Basic Synchronization (Lectures 13-14): synchronized inventory lock in OrderService
 * - Clean resource management & termination
 */
public class Main {

    public static void main(String[] args) {
        // Startup Banner
        System.out.println("============================================================");
        System.out.println("          WELCOME TO CANTEENX SMART CAMPUS SYSTEM           ");
        System.out.println("    Automated Canteen Ordering & Inventory Management       ");
        System.out.println("============================================================");
        System.out.println("  Initializing system components...");

        // Demonstrate Multithreading (Lec 9-12): Background Daemon Thread
        // Background monitor thread that simulates periodic health/order polling
        Thread orderMonitorThread = new Thread(new OrderStatusMonitor(), "OrderMonitorThread");
        orderMonitorThread.setDaemon(true); // Daemon thread exits automatically when main thread terminates
        orderMonitorThread.setPriority(Thread.MIN_PRIORITY); // Lower priority so console I/O is never hindered
        orderMonitorThread.start(); // Moves thread from NEW to RUNNABLE state

        ReportExporter.logActivity("CanteenX application launched. Monitor thread started.");

        // Start user interaction via Scanner and MainMenu
        Scanner scanner = new Scanner(System.in);
        try {
            MainMenu mainMenu = new MainMenu(scanner);
            mainMenu.display();
        } catch (Exception e) {
            System.err.println("\n[FATAL] An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Graceful shutdown sequence
            System.out.println("\n============================================================");
            System.out.println("  Shutting down CanteenX system...");

            // Interrupt background thread if still active
            if (orderMonitorThread.isAlive()) {
                orderMonitorThread.interrupt();
            }

            // Close persistent database connection
            DBConnection.closeConnection();

            // Close scanner resource
            scanner.close();

            ReportExporter.logActivity("CanteenX application terminated cleanly.");
            System.out.println("  Thank you for using CanteenX. Have a great day!");
            System.out.println("============================================================");
        }
    }

    /**
     * Runnable task simulating periodic background monitoring.
     * Demonstrates Runnable interface, run(), sleep(), and InterruptedException handling.
     */
    private static class OrderStatusMonitor implements Runnable {
        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Sleep for 60 seconds (TIMED_WAITING state)
                    Thread.sleep(60000);
                    // Periodic background check notification (silent logging)
                    ReportExporter.logActivity("[MonitorThread] Background health check completed.");
                }
            } catch (InterruptedException e) {
                // Thread interrupted on shutdown (TERMINATED state)
                Thread.currentThread().interrupt();
            }
        }
    }
}
