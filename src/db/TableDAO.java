package db;

import exception.DatabaseConnectionException;
import exception.TableOccupiedException;
import model.RestaurantTable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the restaurant_tables table.
 * Handles all CRUD operations for restaurant tables.
 * 
 * Uses prepared statements for all queries to prevent SQL injection.
 */
public class TableDAO {

    private Connection connection;

    /**
     * Constructor — gets the database connection from the singleton.
     * 
     * @throws DatabaseConnectionException if the connection fails
     */
    public TableDAO() throws DatabaseConnectionException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * CREATE — Adds a new restaurant table to the database.
     * 
     * @param table the RestaurantTable to add
     * @throws TableOccupiedException if the table cannot be added
     */
    public void addTable(RestaurantTable table) throws TableOccupiedException {
        String sql = "INSERT INTO restaurant_tables (table_number, capacity, is_occupied) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, table.getTableNumber());
            stmt.setInt(2, table.getCapacity());
            stmt.setBoolean(3, table.isOccupied());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new TableOccupiedException("Failed to add table: no rows affected.");
            }

            // Get the auto-generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    table.setId(generatedKeys.getInt(1));
                }
            }

            System.out.println("Table " + table.getTableNumber() + " added successfully.");

        } catch (SQLException e) {
            throw new TableOccupiedException("Error adding table: " + e.getMessage());
        }
    }

    /**
     * READ — Retrieves all restaurant tables from the database.
     * 
     * @return a list of all RestaurantTables
     * @throws TableOccupiedException if the query fails
     */
    public List<RestaurantTable> getAllTables() throws TableOccupiedException {
        List<RestaurantTable> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                RestaurantTable table = new RestaurantTable();
                table.setId(rs.getInt("id"));
                table.setTableNumber(rs.getInt("table_number"));
                table.setCapacity(rs.getInt("capacity"));
                table.setOccupied(rs.getBoolean("is_occupied"));
                tables.add(table);
            }

        } catch (SQLException e) {
            throw new TableOccupiedException("Error retrieving tables: " + e.getMessage());
        }

        return tables;
    }

    /**
     * READ — Retrieves a single table by its ID.
     * 
     * @param id the ID of the table to find
     * @return the RestaurantTable, or null if not found
     * @throws TableOccupiedException if the query fails
     */
    public RestaurantTable getTableById(int id) throws TableOccupiedException {
        String sql = "SELECT * FROM restaurant_tables WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    RestaurantTable table = new RestaurantTable();
                    table.setId(rs.getInt("id"));
                    table.setTableNumber(rs.getInt("table_number"));
                    table.setCapacity(rs.getInt("capacity"));
                    table.setOccupied(rs.getBoolean("is_occupied"));
                    return table;
                }
            }

        } catch (SQLException e) {
            throw new TableOccupiedException("Error retrieving table with ID " + id + ": " + e.getMessage());
        }

        return null;
    }

    /**
     * READ — Retrieves only available (not occupied) tables.
     * 
     * @return a list of available RestaurantTables
     * @throws TableOccupiedException if the query fails
     */
    public List<RestaurantTable> getAvailableTables() throws TableOccupiedException {
        List<RestaurantTable> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables WHERE is_occupied = FALSE";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                RestaurantTable table = new RestaurantTable();
                table.setId(rs.getInt("id"));
                table.setTableNumber(rs.getInt("table_number"));
                table.setCapacity(rs.getInt("capacity"));
                table.setOccupied(rs.getBoolean("is_occupied"));
                tables.add(table);
            }

        } catch (SQLException e) {
            throw new TableOccupiedException("Error retrieving available tables: " + e.getMessage());
        }

        return tables;
    }

    /**
     * UPDATE — Updates an existing restaurant table.
     * 
     * @param table the RestaurantTable with updated fields
     * @throws TableOccupiedException if the table cannot be updated
     */
    public void updateTable(RestaurantTable table) throws TableOccupiedException {
        String sql = "UPDATE restaurant_tables SET table_number = ?, capacity = ?, is_occupied = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, table.getTableNumber());
            stmt.setInt(2, table.getCapacity());
            stmt.setBoolean(3, table.isOccupied());
            stmt.setInt(4, table.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new TableOccupiedException("Table with ID " + table.getId() + " not found.");
            }

            System.out.println("Table " + table.getTableNumber() + " updated successfully.");

        } catch (SQLException e) {
            throw new TableOccupiedException("Error updating table: " + e.getMessage());
        }
    }

    /**
     * UPDATE — Marks a table as occupied or available.
     * This is a convenience method used when opening/closing orders.
     * 
     * @param tableId the ID of the table
     * @param occupied true to mark as occupied, false for available
     * @throws TableOccupiedException if the update fails
     */
    public void setTableOccupied(int tableId, boolean occupied) throws TableOccupiedException {
        String sql = "UPDATE restaurant_tables SET is_occupied = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, occupied);
            stmt.setInt(2, tableId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new TableOccupiedException("Table with ID " + tableId + " not found.");
            }

        } catch (SQLException e) {
            throw new TableOccupiedException("Error updating table status: " + e.getMessage());
        }
    }

    /**
     * DELETE — Removes a restaurant table from the database by its ID.
     * 
     * @param id the ID of the table to delete
     * @throws TableOccupiedException if the table cannot be deleted
     */
    public void deleteTable(int id) throws TableOccupiedException {
        String sql = "DELETE FROM restaurant_tables WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new TableOccupiedException("Table with ID " + id + " not found.");
            }

            System.out.println("Table with ID " + id + " deleted successfully.");

        } catch (SQLException e) {
            throw new TableOccupiedException("Error deleting table: " + e.getMessage());
        }
    }
}
