package db;

import exception.DatabaseConnectionException;
import exception.InvalidMenuItemException;
import model.MenuItem;
import model.FoodItem;
import model.DrinkItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the menu_items table.
 * 
 * A DAO is a regular Java class whose only job is to run SQL queries
 * for one specific thing. This keeps all the SQL in one place
 * instead of scattered everywhere in the code.
 * 
 * All methods use JDBC prepared statements to prevent SQL injection.
 */
public class MenuItemDAO {

    // Reference to the singleton database connection
    private Connection connection;

    /**
     * Constructor — gets the database connection from the singleton.
     * 
     * @throws DatabaseConnectionException if the connection fails
     */
    public MenuItemDAO() throws DatabaseConnectionException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * CREATE — Adds a new menu item to the database.
     * Uses a prepared statement with placeholders (?) to prevent SQL injection.
     * 
     * @param item the MenuItem to add (can be FoodItem or DrinkItem)
     * @throws InvalidMenuItemException if the item cannot be added
     */
    public void addMenuItem(MenuItem item) throws InvalidMenuItemException {
        String sql = "INSERT INTO menu_items (name, price, description, type, is_vegetarian, size, is_alcoholic) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, item.getName());
            stmt.setDouble(2, item.getPrice());
            stmt.setString(3, item.getDescription());

            // Determine type and set type-specific fields
            if (item instanceof FoodItem) {
                FoodItem food = (FoodItem) item;
                stmt.setString(4, "FOOD");
                stmt.setBoolean(5, food.isVegetarian());
                stmt.setNull(6, Types.VARCHAR);       // size is null for food
                stmt.setBoolean(7, false);              // is_alcoholic is false for food
            } else if (item instanceof DrinkItem) {
                DrinkItem drink = (DrinkItem) item;
                stmt.setString(4, "DRINK");
                stmt.setBoolean(5, false);              // is_vegetarian is false for drinks
                stmt.setString(6, drink.getSize());
                stmt.setBoolean(7, drink.isAlcoholic());
            }

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new InvalidMenuItemException("Failed to add menu item: no rows affected.");
            }

            // Get the auto-generated ID and set it on the object
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }

            System.out.println("Menu item added successfully: " + item.getName());

        } catch (SQLException e) {
            throw new InvalidMenuItemException("Error adding menu item: " + e.getMessage());
        }
    }

    /**
     * READ — Retrieves all menu items from the database.
     * Demonstrates polymorphism: FoodItem and DrinkItem are both stored as MenuItem
     * in the list, but each keeps its own specific fields.
     * 
     * @return a list of all MenuItems (FoodItems and DrinkItems)
     * @throws InvalidMenuItemException if the query fails
     */
    public List<MenuItem> getAllMenuItems() throws InvalidMenuItemException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                MenuItem item = buildMenuItemFromResultSet(rs);
                items.add(item);
            }

        } catch (SQLException e) {
            throw new InvalidMenuItemException("Error retrieving menu items: " + e.getMessage());
        }

        return items;
    }

    /**
     * READ — Retrieves a single menu item by its ID.
     * 
     * @param id the ID of the menu item to find
     * @return the MenuItem, or null if not found
     * @throws InvalidMenuItemException if the query fails
     */
    public MenuItem getMenuItemById(int id) throws InvalidMenuItemException {
        String sql = "SELECT * FROM menu_items WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return buildMenuItemFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            throw new InvalidMenuItemException("Error retrieving menu item with ID " + id + ": " + e.getMessage());
        }

        return null;  // Not found
    }

    /**
     * READ — Retrieves menu items filtered by type (FOOD or DRINK).
     * 
     * @param type the type to filter by ("FOOD" or "DRINK")
     * @return a list of matching MenuItems
     * @throws InvalidMenuItemException if the query fails
     */
    public List<MenuItem> getMenuItemsByType(String type) throws InvalidMenuItemException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE type = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(buildMenuItemFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            throw new InvalidMenuItemException("Error retrieving menu items by type: " + e.getMessage());
        }

        return items;
    }

    /**
     * UPDATE — Updates an existing menu item in the database.
     * 
     * @param item the MenuItem with updated fields
     * @throws InvalidMenuItemException if the item cannot be updated
     */
    public void updateMenuItem(MenuItem item) throws InvalidMenuItemException {
        String sql = "UPDATE menu_items SET name = ?, price = ?, description = ?, type = ?, is_vegetarian = ?, size = ?, is_alcoholic = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, item.getName());
            stmt.setDouble(2, item.getPrice());
            stmt.setString(3, item.getDescription());

            if (item instanceof FoodItem) {
                FoodItem food = (FoodItem) item;
                stmt.setString(4, "FOOD");
                stmt.setBoolean(5, food.isVegetarian());
                stmt.setNull(6, Types.VARCHAR);
                stmt.setBoolean(7, false);
            } else if (item instanceof DrinkItem) {
                DrinkItem drink = (DrinkItem) item;
                stmt.setString(4, "DRINK");
                stmt.setBoolean(5, false);
                stmt.setString(6, drink.getSize());
                stmt.setBoolean(7, drink.isAlcoholic());
            }

            stmt.setInt(8, item.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new InvalidMenuItemException("Menu item with ID " + item.getId() + " not found.");
            }

            System.out.println("Menu item updated successfully: " + item.getName());

        } catch (SQLException e) {
            throw new InvalidMenuItemException("Error updating menu item: " + e.getMessage());
        }
    }

    /**
     * DELETE — Removes a menu item from the database by its ID.
     * 
     * @param id the ID of the menu item to delete
     * @throws InvalidMenuItemException if the item cannot be deleted
     */
    public void deleteMenuItem(int id) throws InvalidMenuItemException {
        String sql = "DELETE FROM menu_items WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new InvalidMenuItemException("Menu item with ID " + id + " not found.");
            }

            System.out.println("Menu item with ID " + id + " deleted successfully.");

        } catch (SQLException e) {
            throw new InvalidMenuItemException("Error deleting menu item: " + e.getMessage());
        }
    }

    /**
     * Helper method — builds a MenuItem (FoodItem or DrinkItem) from a ResultSet row.
     * This is where polymorphism happens: we check the 'type' column and create
     * the correct subclass.
     * 
     * @param rs the ResultSet positioned at the current row
     * @return a FoodItem or DrinkItem based on the type column
     * @throws SQLException if there's an error reading the ResultSet
     */
    private MenuItem buildMenuItemFromResultSet(ResultSet rs) throws SQLException {
        String type = rs.getString("type");

        if ("FOOD".equals(type)) {
            FoodItem food = new FoodItem();
            food.setId(rs.getInt("id"));
            food.setName(rs.getString("name"));
            food.setPrice(rs.getDouble("price"));
            food.setDescription(rs.getString("description"));
            food.setVegetarian(rs.getBoolean("is_vegetarian"));
            return food;
        } else {
            DrinkItem drink = new DrinkItem();
            drink.setId(rs.getInt("id"));
            drink.setName(rs.getString("name"));
            drink.setPrice(rs.getDouble("price"));
            drink.setDescription(rs.getString("description"));
            drink.setSize(rs.getString("size"));
            drink.setAlcoholic(rs.getBoolean("is_alcoholic"));
            return drink;
        }
    }
}
