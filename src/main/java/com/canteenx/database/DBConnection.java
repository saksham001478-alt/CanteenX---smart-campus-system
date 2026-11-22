package com.canteenx.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton database connection manager for CanteenX.
 * Loads configuration from db.properties and provides a connection to MySQL.
 * Includes availability check to support seamless offline demo mode.
 *
 * @author CanteenX Team
 */
public final class DBConnection {

    private static Connection connection = null;
    private static final Properties PROPERTIES = new Properties();
    private static final String PROPERTIES_FILE = "db.properties";
    private static Boolean available = null;

    private DBConnection() {
    }

    /**
     * Checks if MySQL database is reachable.
     */
    public static boolean isAvailable() {
        if (available != null) {
            return available;
        }
        try {
            Connection conn = getConnection();
            available = (conn != null && !conn.isClosed());
        } catch (Exception e) {
            available = false;
        }
        return available;
    }

    /**
     * Returns the singleton database {@link Connection}.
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
                }
            }
        } catch (IOException e) {
            throw new SQLException("Failed to load db.properties: " + e.getMessage(), e);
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
            } catch (SQLException ignored) {
            }
        }
    }

    private static void loadProperties() throws IOException {
        InputStream inputStream = DBConnection.class.getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE);

        if (inputStream == null) {
            File file = new File("src/main/resources/" + PROPERTIES_FILE);
            if (file.exists()) {
                inputStream = new FileInputStream(file);
            } else {
                file = new File(PROPERTIES_FILE);
                if (file.exists()) {
                    inputStream = new FileInputStream(file);
                }
            }
        }

        if (inputStream != null) {
            try (InputStream is = inputStream) {
                PROPERTIES.load(is);
            }
        } else {
            PROPERTIES.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            PROPERTIES.setProperty("db.url", "jdbc:mysql://localhost:3306/canteenx_db");
            PROPERTIES.setProperty("db.username", "root");
            PROPERTIES.setProperty("db.password", "root");
        }
    }
}
