package com.tourbooking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DatabaseConnection — Singleton Pattern with Password Validation
 * -----------------------------------------------
 * Guarantees only ONE MySQL connection exists for the entire application.
 * Includes password validation and retry logic.
 *
 * Credentials are read from db.properties so you never hard-code passwords.
 *
 * How to configure:
 *   Edit src/main/resources/db.properties
 *   Set db.url, db.username, db.password
 */
public class DatabaseConnection {

    /** The single shared instance of this class (Singleton) */
    private static DatabaseConnection instance;

    /** The active JDBC connection to MySQL */
    private Connection connection;
    
    /** Stores the current database credentials */
    private String currentUrl;
    private String currentUsername;
    private String currentPassword;
    private String currentDriver;

    // ----------------------------------------------------------------
    // Private constructor — only called once by getInstance()
    // Loads db.properties and opens the MySQL connection
    // ----------------------------------------------------------------
    private DatabaseConnection() {
        try {
            // Load database credentials from db.properties
            Properties props = loadProperties();

            this.currentUrl      = props.getProperty("db.url");
            this.currentUsername = props.getProperty("db.username");
            this.currentPassword = props.getProperty("db.password");
            this.currentDriver   = props.getProperty("db.driver");

            // Attempt to establish connection
            establishConnection();

        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "[DB] MySQL JDBC driver not found. Check pom.xml dependency.", e);
        } catch (SQLException e) {
            String errorMsg = e.getMessage().toLowerCase();
            if (errorMsg.contains("access denied") || errorMsg.contains("password")) {
                throw new RuntimeException(
                    "[DB] ❌ DATABASE PASSWORD INCORRECT!\n" +
                    "✓ Fix: Update db.password in src/main/resources/db.properties\n" +
                    "Error: " + e.getMessage(), e);
            } else {
                throw new RuntimeException(
                    "[DB] ❌ Cannot connect to MySQL. Check db.properties.\n" +
                    "Error: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Establishes the database connection using current credentials
     */
    private void establishConnection() throws ClassNotFoundException, SQLException {
        // Register the MySQL JDBC driver with DriverManager
        Class.forName(currentDriver);

        // Open the connection — throws SQLException if credentials wrong
        connection = DriverManager.getConnection(currentUrl, currentUsername, currentPassword);

        // Auto-commit: each INSERT/UPDATE/DELETE commits immediately
        connection.setAutoCommit(true);

        System.out.println("[DB] ✓ Connected to MySQL successfully.");
    }

    // ----------------------------------------------------------------
    // getInstance() — Thread-safe Singleton access
    // Returns the existing connection or creates a new one if needed
    // ----------------------------------------------------------------
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null || !instance.isAlive()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /** Returns the active JDBC Connection object for executing SQL */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Validates if a connection can be established with the given password
     * without disconnecting the current connection
     * 
     * @param password The password to test
     * @return true if connection succeeds, false otherwise
     */
    public static boolean validatePassword(String password) {
        try {
            // Load properties to get URL, username, and driver
            Properties props = new Properties();
            try (InputStream in = DatabaseConnection.class.getClassLoader()
                                                           .getResourceAsStream("db.properties")) {
                if (in == null) return false;
                props.load(in);
            }
            
            String url = props.getProperty("db.url");
            String username = props.getProperty("db.username");
            String driver = props.getProperty("db.driver");

            Class.forName(driver);
            Connection testConnection = DriverManager.getConnection(url, username, password);
            testConnection.close();
            
            System.out.println("[DB] ✓ Password validation successful!");
            return true;
        } catch (Exception e) {
            System.out.println("[DB] ✗ Password validation failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reconnects to the database with a new password
     * 
     * @param newPassword The new database password to use
     * @return true if reconnection succeeds, false otherwise
     */
    public synchronized boolean reconnectWithPassword(String newPassword) {
        try {
            // Close existing connection
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }

            // Update password and try to reconnect
            this.currentPassword = newPassword;
            establishConnection();
            
            System.out.println("[DB] ✓ Reconnected with new password!");
            return true;
        } catch (Exception e) {
            System.err.println("[DB] ✗ Failed to reconnect: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets the current database password (for debugging only)
     */
    public String getCurrentPassword() {
        return currentPassword;
    }

    /** Returns true if the connection is open and valid */
    private boolean isAlive() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    /** Called on application exit to release the database connection */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }

    /** Reads db.properties from the classpath (resources folder) */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader()
                                        .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new RuntimeException(
                    "[DB] db.properties not found in src/main/resources/");
            }
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException(
                "[DB] Failed to load db.properties: " + e.getMessage(), e);
        }
        return props;
    }
}
