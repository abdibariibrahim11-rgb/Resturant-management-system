package db;

import exception.DatabaseConnectionException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton class that manages the database connection to MariaDB.
 * Only one connection instance exists throughout the application.
 * 
 * Singleton pattern: the constructor is private, so no other class
 * can create a DatabaseConnection object. Instead, they call getInstance().
 */
public class DatabaseConnection {

    // The single instance of this class (Singleton pattern)
    private static DatabaseConnection instance;

    // The actual JDBC connection to MariaDB
    private Connection connection;

    // Connection details
    private static final String URL = "jdbc:mariadb://localhost:3306/restaurant_db";
    private static final String USER = "root";
    private static final String PASSWORD = "abdi5539";  // MARIADB PASSWORD!

    /**
     * Private constructor — prevents other classes from creating new instances.
     * This is the key part of the Singleton pattern.
     * 
     * @throws DatabaseConnectionException if the connection to MariaDB fails
     */
    private DatabaseConnection() throws DatabaseConnectionException {
        try {
            // Load the MariaDB JDBC driver
            Class.forName("org.mariadb.jdbc.Driver");
            // Establish the connection
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connection established successfully.");
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectionException("MariaDB JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to connect to database: " + e.getMessage());
        }
    }

    /**
     * Returns the single instance of DatabaseConnection.
     * If no instance exists yet, it creates one (lazy initialization).
     * If the existing connection is closed, it creates a new one.
     * 
     * @return the singleton DatabaseConnection instance
     * @throws DatabaseConnectionException if the connection cannot be established
     */
    public static DatabaseConnection getInstance() throws DatabaseConnectionException {
        try {
            if (instance == null || instance.connection == null || instance.connection.isClosed()) {
                instance = new DatabaseConnection();
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error checking connection status: " + e.getMessage());
        }
        return instance;
    }

    /**
     * Returns the JDBC Connection object for executing SQL queries.
     * 
     * @return the active database connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Closes the database connection and resets the singleton instance.
     * Should be called when the application shuts down.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        } finally {
            instance = null;
        }
    }
}
