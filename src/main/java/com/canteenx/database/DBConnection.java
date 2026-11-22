package com.canteenx.database;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton database connection manager for CanteenX.
 * Loads configuration from db.properties on the classpath and provides
 * a single shared {@link Connection} to the MySQL database.
 *
 * @author CanteenX Team
 */
public final class DBConnection {

    /** The single shared connection instance. */
    private static Connection connection = null;

    /** Configuration properties loaded from db.properties. */
    private static final Properties PROPERTIES = new Properties();

    /** Properties file name on the classpath. */
    private static final String PROPERTIES_FILE = "db.properties";

    // Private constructor prevents instantiation
    private DBConnection() {
        // utility class – no instances
    }

    /**
     * Returns the singleton database {@link Connection}.
     * Creates and configures the connection on first call.
     *
     * @return a live {@link Connection} to canteenx_db
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                loadProperties();
                String driver = PROPERTIES.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
                String url = PROPERTIES.getProperty("db.url", "jdbc:mysql://localhost:3306/canteenx_db");
                String username = PROPERTIES.getProperty("db.username", "root");
                String password = PROPERTIES.getProperty("db.password", "root");

                try {
                    Class.forName(driver);
                    connection = DriverManager.getConnection(url, username, password);
                } catch (ClassNotFoundException e) {
                    throw new SQLException("MySQL JDBC Driver class not found: " + driver, e);
                } catch (SQLException e) {
                    throw new SQLException("Could not connect to MySQL database at '" + url + 
                            "'.\nPlease check that MySQL service is running and credentials in db.properties match your MySQL password.", e);
                }
            }
        } catch (IOException e) {
            throw new SQLException("Failed to load database properties: " + e.getMessage(), e);
        }
        return connection;
    }

    /**
     * Closes the singleton database connection if it is open.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("[DBConnection] Database connection closed.");
            } catch (SQLException e) {
                System.err.println("[DBConnection] ERROR: Failed to close the database connection.");
                e.printStackTrace();
            }
        }
    }

    /**
     * Loads database properties from the classpath resource file or file system fallback.
     */
    private static void loadProperties() throws IOException {
        InputStream inputStream = DBConnection.class.getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE);
        
        if (inputStream == null) {
            // Fallback 1: check src/main/resources/db.properties
            java.io.File file = new java.io.File("src/main/resources/" + PROPERTIES_FILE);
            if (file.exists()) {
                inputStream = new java.io.FileInputStream(file);
            } else {
                // Fallback 2: check current directory db.properties
                file = new java.io.File(PROPERTIES_FILE);
                if (file.exists()) {
                    inputStream = new java.io.FileInputStream(file);
                }
            }
        }

        if (inputStream != null) {
            try (InputStream is = inputStream) {
                PROPERTIES.load(is);
            }
        } else {
            // Set sensible default properties so system can still attempt connection
            PROPERTIES.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            PROPERTIES.setProperty("db.url", "jdbc:mysql://localhost:3306/canteenx_db");
            PROPERTIES.setProperty("db.username", "root");
            PROPERTIES.setProperty("db.password", "root");
        }
    }
}
