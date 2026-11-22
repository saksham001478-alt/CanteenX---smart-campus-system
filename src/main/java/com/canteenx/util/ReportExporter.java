package com.canteenx.util;

import com.canteenx.model.WastageRecord;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Utility class for exporting reports to files.
 * Demonstrates file handling with BufferedWriter, FileWriter, and try-with-resources.
 */
public final class ReportExporter {

    private static final String REPORTS_DIR = "f:\\Canteenx\\reports";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Private constructor to prevent instantiation
    private ReportExporter() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Ensures the reports directory exists.
     */
    private static void ensureReportsDirectory() throws IOException {
        Path reportsPath = Paths.get(REPORTS_DIR);
        if (!Files.exists(reportsPath)) {
            Files.createDirectories(reportsPath);
        }
    }

    /**
     * Exports sales report data to a CSV file.
     *
     * @param salesData List of maps containing sales data
     * @param fileName  Name of the output file
     */
    public static void exportSalesReport(List<Map<String, Object>> salesData, String fileName) throws IOException {
        ensureReportsDirectory();
        String filePath = REPORTS_DIR + File.separator + fileName;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write header
            writer.write("========================================");
            writer.newLine();
            writer.write("       CANTEENX SALES REPORT");
            writer.newLine();
            writer.write("  Generated: " + LocalDateTime.now().format(TIMESTAMP_FORMAT));
            writer.newLine();
            writer.write("========================================");
            writer.newLine();
            writer.newLine();

            // Write CSV header
            writer.write("Item Name,Quantity Sold,Revenue");
            writer.newLine();
            writer.write("----------------------------------------");
            writer.newLine();

            // Write data rows
            double totalRevenue = 0;
            int totalQuantity = 0;

            for (Map<String, Object> row : salesData) {
                String itemName = row.getOrDefault("item_name", "Unknown").toString();
                String quantity = row.getOrDefault("quantity_sold", "0").toString();
                String revenue = row.getOrDefault("revenue", "0.0").toString();

                writer.write(String.format("%s,%s,%s", itemName, quantity, revenue));
                writer.newLine();

                try {
                    totalQuantity += Integer.parseInt(quantity);
                    totalRevenue += Double.parseDouble(revenue);
                } catch (NumberFormatException ignored) {
                    // Skip invalid numbers in totals
                }
            }

            writer.newLine();
            writer.write("----------------------------------------");
            writer.newLine();
            writer.write(String.format("TOTAL,%d,%.2f", totalQuantity, totalRevenue));
            writer.newLine();
            writer.write("========================================");
            writer.newLine();

            logActivity("Sales report exported to " + fileName);
        }
    }

    /**
     * Exports wastage records to a formatted text file.
     *
     * @param records  List of wastage records
     * @param fileName Name of the output file
     */
    public static void exportWastageReport(List<WastageRecord> records, String fileName) throws IOException {
        ensureReportsDirectory();
        String filePath = REPORTS_DIR + File.separator + fileName;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write header
            writer.write("========================================");
            writer.newLine();
            writer.write("     CANTEENX WASTAGE REPORT");
            writer.newLine();
            writer.write("  Generated: " + LocalDateTime.now().format(TIMESTAMP_FORMAT));
            writer.newLine();
            writer.write("========================================");
            writer.newLine();
            writer.newLine();

            // Write CSV header
            writer.write("Food Item,Quantity,Date,Reason");
            writer.newLine();
            writer.write("----------------------------------------");
            writer.newLine();

            // Write data rows
            int totalWastage = 0;
            for (WastageRecord record : records) {
                writer.write(String.format("%s,%d,%s,%s",
                        record.getFoodItemName(),
                        record.getQuantity(),
                        record.getDate(),
                        record.getReason()));
                writer.newLine();
                totalWastage += record.getQuantity();
            }

            writer.newLine();
            writer.write("----------------------------------------");
            writer.newLine();
            writer.write(String.format("TOTAL WASTAGE: %d units", totalWastage));
            writer.newLine();
            writer.write("========================================");
            writer.newLine();

            logActivity("Wastage report exported to " + fileName);
        }
    }

    /**
     * Logs activity messages to the activity log file.
     * Appends to f:\Canteenx\reports\activity.log with timestamp.
     *
     * @param message The activity message to log
     */
    public static void logActivity(String message) {
        try {
            ensureReportsDirectory();
            String logPath = REPORTS_DIR + File.separator + "activity.log";

            try (FileWriter writer = new FileWriter(logPath, true)) {
                String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
                writer.write("[" + timestamp + "] " + message + System.lineSeparator());
            }
        } catch (IOException e) {
            // Silently fail for logging - don't crash the app
            System.err.println("[WARNING] Could not write to activity log: " + e.getMessage());
        }
    }
}
