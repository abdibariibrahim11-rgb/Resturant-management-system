package ui;

import db.DatabaseConnection;
import db.MenuItemDAO;
import db.TableDAO;
import db.OrderDAO;
import exception.DatabaseConnectionException;
import exception.InvalidMenuItemException;
import exception.TableOccupiedException;
import exception.OrderNotFoundException;
import exception.InvalidInputException;
import model.MenuItem;
import model.FoodItem;
import model.DrinkItem;
import model.RestaurantTable;
import model.Order;
import model.OrderItem;

import java.util.List;

/**
 * Main driver class for the Restaurant Management System.
 * This class controls the overall program flow and connects
 * the displayed menus with the user's validated input.
 * It integrates the UI layer with the database layer (DAOs).
 *
 * Members: Paulo, Yassine, Abdi
 * Date: April 2026
 * Program: CPRG211 Final Project — Restaurant Management System
 * Description: Entry point of the application. Displays menus, reads
 *              validated input, and calls DAO methods to perform CRUD
 *              operations on menu items, tables, and orders in MariaDB.
 *              Inputs: user menu choices, item details, table info, order data.
 *              Processing: validates input, calls DAOs for database operations.
 *              Outputs: displays query results, success/error messages.
 */
public class MainApp {

    private MenuDisplay menuDisplay;
    private InputValidator validator;
    private MenuItemDAO menuItemDAO;
    private TableDAO tableDAO;
    private OrderDAO orderDAO;

    /**
     * Constructs the main application and initializes
     * the menu display, input validator, and DAO objects.
     *
     * @throws DatabaseConnectionException if the database connection fails
     */
    public MainApp() throws DatabaseConnectionException {
        menuDisplay = new MenuDisplay();
        validator = new InputValidator();
        menuItemDAO = new MenuItemDAO();
        tableDAO = new TableDAO();
        orderDAO = new OrderDAO();
    }

    /**
     * Starts and runs the main application loop.
     * Catches all exceptions to prevent crashes.
     * @throws DatabaseConnectionException 
     */
    public void run() throws DatabaseConnectionException {
        boolean running = true;

        System.out.println("Welcome to the Restaurant Management System!");

        while (running) {
            try {
                menuDisplay.showMainMenu();
                int choice = validator.getValidatedChoice(1, 4);

                switch (choice) {
                    case 1:
                        handleMenuItems();
                        break;
                    case 2:
                        handleTables();
                        break;
                    case 3:
                        handleOrders();
                        break;
                    case 4:
                        System.out.println("Exiting the system. Thank you!");
                        running = false;
                        break;
                }
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }

        // Clean up resources on exit
        validator.close();
        DatabaseConnection.getInstance().closeConnection();
    }

    // ========================
    //   MENU ITEM HANDLERS
    // ========================

    /**
     * Handles the menu item management submenu.
     * Connects user choices to MenuItemDAO methods.
     */
    private void handleMenuItems() {
        boolean back = false;

        while (!back) {
            try {
                menuDisplay.showMenuItemMenu();
                int choice = validator.getValidatedChoice(1, 5);

                switch (choice) {
                    case 1:
                        viewAllMenuItems();
                        break;
                    case 2:
                        addMenuItem();
                        break;
                    case 3:
                        updateMenuItem();
                        break;
                    case 4:
                        deleteMenuItem();
                        break;
                    case 5:
                        back = true;
                        break;
                }
            } catch (InvalidMenuItemException e) {
                System.out.println("Menu item error: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Input error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    /**
     * Displays all menu items from the database.
     *
     * @throws InvalidMenuItemException if the query fails
     */
    private void viewAllMenuItems() throws InvalidMenuItemException {
        List<MenuItem> items = menuItemDAO.getAllMenuItems();

        if (items.isEmpty()) {
            System.out.println("\nNo menu items found.");
            return;
        }

        System.out.println("\n--- All Menu Items ---");
        for (MenuItem item : items) {
            displayMenuItem(item);
        }
    }

    /**
     * Displays a single menu item with its details.
     *
     * @param item the MenuItem to display
     */
    private void displayMenuItem(MenuItem item) {
        System.out.printf("  [%d] %s - $%.2f", item.getId(), item.getName(), item.getPrice());

        if (item instanceof FoodItem) {
            FoodItem food = (FoodItem) item;
            System.out.printf(" (Food%s)", food.isVegetarian() ? ", Vegetarian" : "");
        } else if (item instanceof DrinkItem) {
            DrinkItem drink = (DrinkItem) item;
            System.out.printf(" (Drink, %s%s)", drink.getSize(), drink.isAlcoholic() ? ", Alcoholic" : "");
        }

        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            System.out.printf(" — %s", item.getDescription());
        }

        System.out.println();
    }

    /**
     * Prompts the user to add a new menu item (food or drink).
     *
     * @throws InvalidMenuItemException if the item cannot be added
     * @throws InvalidInputException if the input is invalid
     */
    private void addMenuItem() throws InvalidMenuItemException, InvalidInputException {
        System.out.println("\nAdd new menu item:");
        System.out.println("1. Food");
        System.out.println("2. Drink");
        int type = validator.getValidatedChoice(1, 2);

        String name = validator.getStringInput("Enter name: ");
        double price = validator.getDoubleInput("Enter price: ");

        if (price <= 0) {
            throw new InvalidInputException("Price must be greater than zero.");
        }

        String description = validator.getStringInput("Enter description: ");

        if (type == 1) {
            // Food item
            boolean isVegetarian = validator.getYesNoInput("Is it vegetarian?");

            FoodItem food = new FoodItem();
            food.setName(name);
            food.setPrice(price);
            food.setDescription(description);
            food.setVegetarian(isVegetarian);

            menuItemDAO.addMenuItem(food);
        } else {
            // Drink item
            String size = validator.getStringInput("Enter size (S/M/L): ");
            boolean isAlcoholic = validator.getYesNoInput("Is it alcoholic?");

            DrinkItem drink = new DrinkItem();
            drink.setName(name);
            drink.setPrice(price);
            drink.setDescription(description);
            drink.setSize(size);
            drink.setAlcoholic(isAlcoholic);

            menuItemDAO.addMenuItem(drink);
        }
    }

    /**
     * Prompts the user to update an existing menu item.
     *
     * @throws InvalidMenuItemException if the item cannot be updated
     * @throws InvalidInputException if the input is invalid
     */
    private void updateMenuItem() throws InvalidMenuItemException, InvalidInputException {
        viewAllMenuItems();

        int id = validator.getIntInput("\nEnter the ID of the item to update: ");
        MenuItem item = menuItemDAO.getMenuItemById(id);

        if (item == null) {
            throw new InvalidMenuItemException("Menu item with ID " + id + " not found.");
        }

        System.out.println("Updating: " + item.getName());
        System.out.println("Press Enter to keep current value.");

        String name = validator.getStringInput("New name [" + item.getName() + "]: ");
        item.setName(name.isEmpty() ? item.getName() : name);

        double price = validator.getDoubleInput("New price [" + item.getPrice() + "]: ");
        if (price > 0) {
            item.setPrice(price);
        }

        String description = validator.getStringInput("New description [" + item.getDescription() + "]: ");
        item.setDescription(description.isEmpty() ? item.getDescription() : description);

        if (item instanceof FoodItem) {
            FoodItem food = (FoodItem) item;
            boolean isVegetarian = validator.getYesNoInput("Is it vegetarian? (currently: " + food.isVegetarian() + ")");
            food.setVegetarian(isVegetarian);
        } else if (item instanceof DrinkItem) {
            DrinkItem drink = (DrinkItem) item;
            String size = validator.getStringInput("New size [" + drink.getSize() + "]: ");
            drink.setSize(size.isEmpty() ? drink.getSize() : size);
            boolean isAlcoholic = validator.getYesNoInput("Is it alcoholic? (currently: " + drink.isAlcoholic() + ")");
            drink.setAlcoholic(isAlcoholic);
        }

        menuItemDAO.updateMenuItem(item);
    }

    /**
     * Prompts the user to delete a menu item by ID.
     *
     * @throws InvalidMenuItemException if the item cannot be deleted
     */
    private void deleteMenuItem() throws InvalidMenuItemException {
        viewAllMenuItems();

        int id = validator.getIntInput("\nEnter the ID of the item to delete: ");

        if (validator.getYesNoInput("Are you sure you want to delete item " + id + "?")) {
            menuItemDAO.deleteMenuItem(id);
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ========================
    //     TABLE HANDLERS
    // ========================

    /**
     * Handles the restaurant table management submenu.
     * Connects user choices to TableDAO methods.
     */
    private void handleTables() {
        boolean back = false;

        while (!back) {
            try {
                menuDisplay.showTableMenu();
                int choice = validator.getValidatedChoice(1, 5);

                switch (choice) {
                    case 1:
                        viewAllTables();
                        break;
                    case 2:
                        addTable();
                        break;
                    case 3:
                        updateTable();
                        break;
                    case 4:
                        deleteTable();
                        break;
                    case 5:
                        back = true;
                        break;
                }
            } catch (TableOccupiedException e) {
                System.out.println("Table error: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Input error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    /**
     * Displays all restaurant tables from the database.
     *
     * @throws TableOccupiedException if the query fails
     */
    private void viewAllTables() throws TableOccupiedException {
        List<RestaurantTable> tables = tableDAO.getAllTables();

        if (tables.isEmpty()) {
            System.out.println("\nNo tables found.");
            return;
        }

        System.out.println("\n--- All Tables ---");
        for (RestaurantTable table : tables) {
            System.out.printf("  [%d] Table %d — Capacity: %d — %s%n",
                    table.getId(),
                    table.getTableNumber(),
                    table.getCapacity(),
                    table.isOccupied() ? "OCCUPIED" : "AVAILABLE");
        }
    }

    /**
     * Prompts the user to add a new restaurant table.
     *
     * @throws TableOccupiedException if the table cannot be added
     * @throws InvalidInputException if the input is invalid
     */
    private void addTable() throws TableOccupiedException, InvalidInputException {
        System.out.println("\nAdd new table:");

        int tableNumber = validator.getIntInput("Enter table number: ");
        if (tableNumber <= 0) {
            throw new InvalidInputException("Table number must be greater than zero.");
        }

        int capacity = validator.getIntInput("Enter capacity: ");
        if (capacity <= 0) {
            throw new InvalidInputException("Capacity must be greater than zero.");
        }

        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(tableNumber);
        table.setCapacity(capacity);
        table.setOccupied(false);

        tableDAO.addTable(table);
    }

    /**
     * Prompts the user to update an existing table.
     *
     * @throws TableOccupiedException if the table cannot be updated
     * @throws InvalidInputException if the input is invalid
     */
    private void updateTable() throws TableOccupiedException, InvalidInputException {
        viewAllTables();

        int id = validator.getIntInput("\nEnter the ID of the table to update: ");
        RestaurantTable table = tableDAO.getTableById(id);

        if (table == null) {
            throw new TableOccupiedException("Table with ID " + id + " not found.");
        }

        System.out.println("Updating Table " + table.getTableNumber());

        int tableNumber = validator.getIntInput("New table number [" + table.getTableNumber() + "]: ");
        if (tableNumber > 0) {
            table.setTableNumber(tableNumber);
        }

        int capacity = validator.getIntInput("New capacity [" + table.getCapacity() + "]: ");
        if (capacity > 0) {
            table.setCapacity(capacity);
        }

        boolean occupied = validator.getYesNoInput("Is the table occupied? (currently: " + table.isOccupied() + ")");
        table.setOccupied(occupied);

        tableDAO.updateTable(table);
    }

    /**
     * Prompts the user to delete a table by ID.
     *
     * @throws TableOccupiedException if the table cannot be deleted
     */
    private void deleteTable() throws TableOccupiedException {
        viewAllTables();

        int id = validator.getIntInput("\nEnter the ID of the table to delete: ");

        if (validator.getYesNoInput("Are you sure you want to delete table " + id + "?")) {
            tableDAO.deleteTable(id);
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ========================
    //     ORDER HANDLERS
    // ========================

    /**
     * Handles the order management submenu.
     * Connects user choices to OrderDAO methods.
     */
    private void handleOrders() {
        boolean back = false;

        while (!back) {
            try {
                menuDisplay.showOrderMenu();
                int choice = validator.getValidatedChoice(1, 5);

                switch (choice) {
                    case 1:
                        viewAllOrders();
                        break;
                    case 2:
                        createOrder();
                        break;
                    case 3:
                        closeOrder();
                        break;
                    case 4:
                        deleteOrder();
                        break;
                    case 5:
                        back = true;
                        break;
                }
            } catch (OrderNotFoundException e) {
                System.out.println("Order error: " + e.getMessage());
            } catch (TableOccupiedException e) {
                System.out.println("Table error: " + e.getMessage());
            } catch (InvalidMenuItemException e) {
                System.out.println("Menu item error: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Input error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    /**
     * Displays all orders from the database with their items.
     *
     * @throws OrderNotFoundException if the query fails
     */
    private void viewAllOrders() throws OrderNotFoundException {
        List<Order> orders = orderDAO.getAllOrders();

        if (orders.isEmpty()) {
            System.out.println("\nNo orders found.");
            return;
        }

        System.out.println("\n--- All Orders ---");
        for (Order order : orders) {
            System.out.printf("  Order #%d — Table ID: %d — Status: %s — Total: $%.2f%n",
                    order.getId(),
                    order.getTableId(),
                    order.getStatus(),
                    order.getTotalAmount());

            // Display order items
            List<OrderItem> items = order.getOrderItems();
            if (items != null && !items.isEmpty()) {
                for (OrderItem item : items) {
                    System.out.printf("    - %s x%d ($%.2f each)%n",
                            item.getMenuItemName(),
                            item.getQuantity(),
                            item.getMenuItemPrice());
                }
            }
        }
    }

    /**
     * Prompts the user to create a new order for a table,
     * then add items to it.
     *
     * @throws OrderNotFoundException if the order cannot be created
     * @throws TableOccupiedException if the table status cannot be updated
     * @throws InvalidMenuItemException if menu items cannot be retrieved
     * @throws InvalidInputException if the input is invalid
     */
    private void createOrder() throws OrderNotFoundException, TableOccupiedException,
            InvalidMenuItemException, InvalidInputException {

        // Show available tables
        List<RestaurantTable> availableTables = tableDAO.getAvailableTables();
        if (availableTables.isEmpty()) {
            System.out.println("\nNo available tables. Please free a table first.");
            return;
        }

        System.out.println("\n--- Available Tables ---");
        for (RestaurantTable table : availableTables) {
            System.out.printf("  [%d] Table %d — Capacity: %d%n",
                    table.getId(), table.getTableNumber(), table.getCapacity());
        }

        int tableId = validator.getIntInput("Enter table ID for this order: ");

        // Verify the table exists and is available
        RestaurantTable selectedTable = tableDAO.getTableById(tableId);
        if (selectedTable == null) {
            throw new InvalidInputException("Table with ID " + tableId + " not found.");
        }
        if (selectedTable.isOccupied()) {
            throw new TableOccupiedException("Table " + selectedTable.getTableNumber() + " is already occupied.");
        }

        // Create the order
        Order order = new Order();
        order.setTableId(tableId);
        order.setTotalAmount(0.0);
        order.setStatus("OPEN");
        orderDAO.addOrder(order);

        // Mark table as occupied
        tableDAO.setTableOccupied(tableId, true);

        // Add items to the order
        addItemsToOrder(order);

        // Calculate and update total
        double total = orderDAO.calculateOrderTotal(order.getId());
        order.setTotalAmount(total);
        orderDAO.updateOrder(order);

        System.out.printf("Order #%d created. Total: $%.2f%n", order.getId(), total);
    }

    /**
     * Prompts the user to add items to an order.
     * Shows the menu and lets the user pick items and quantities.
     *
     * @param order the Order to add items to
     * @throws InvalidMenuItemException if menu items cannot be retrieved
     * @throws OrderNotFoundException if order items cannot be added
     * @throws InvalidInputException if the input is invalid
     */
    private void addItemsToOrder(Order order) throws InvalidMenuItemException,
            OrderNotFoundException, InvalidInputException {

        boolean addingItems = true;

        while (addingItems) {
            // Show menu items
            List<MenuItem> menuItems = menuItemDAO.getAllMenuItems();
            if (menuItems.isEmpty()) {
                System.out.println("No menu items available. Please add menu items first.");
                return;
            }

            System.out.println("\n--- Menu ---");
            for (MenuItem item : menuItems) {
                displayMenuItem(item);
            }

            int menuItemId = validator.getIntInput("Enter menu item ID to add: ");
            MenuItem selectedItem = menuItemDAO.getMenuItemById(menuItemId);

            if (selectedItem == null) {
                throw new InvalidInputException("Menu item with ID " + menuItemId + " not found.");
            }

            int quantity = validator.getIntInput("Enter quantity: ");
            if (quantity <= 0) {
                throw new InvalidInputException("Quantity must be greater than zero.");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setMenuItemId(menuItemId);
            orderItem.setQuantity(quantity);
            orderDAO.addOrderItem(orderItem);

            System.out.printf("Added %dx %s to order #%d.%n",
                    quantity, selectedItem.getName(), order.getId());

            addingItems = validator.getYesNoInput("Add another item?");
        }
    }

    /**
     * Prompts the user to close an order and free up the table.
     *
     * @throws OrderNotFoundException if the order is not found
     * @throws TableOccupiedException if the table status cannot be updated
     */
    private void closeOrder() throws OrderNotFoundException, TableOccupiedException {
        viewAllOrders();

        int orderId = validator.getIntInput("\nEnter the ID of the order to close: ");
        Order order = orderDAO.getOrderById(orderId);

        if (order == null) {
            throw new OrderNotFoundException("Order with ID " + orderId + " not found.");
        }

        if ("CLOSED".equals(order.getStatus())) {
            System.out.println("Order #" + orderId + " is already closed.");
            return;
        }

        // Calculate final total
        double total = orderDAO.calculateOrderTotal(orderId);
        order.setTotalAmount(total);
        orderDAO.updateOrder(order);

        // Close the order
        orderDAO.closeOrder(orderId);

        // Free the table
        tableDAO.setTableOccupied(order.getTableId(), false);

        System.out.printf("Order #%d closed. Final total: $%.2f. Table freed.%n", orderId, total);
    }

    /**
     * Prompts the user to delete an order by ID.
     *
     * @throws OrderNotFoundException if the order cannot be deleted
     * @throws TableOccupiedException if the table status cannot be updated
     */
    private void deleteOrder() throws OrderNotFoundException, TableOccupiedException {
        viewAllOrders();

        int orderId = validator.getIntInput("\nEnter the ID of the order to delete: ");

        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Order with ID " + orderId + " not found.");
        }

        if (validator.getYesNoInput("Are you sure you want to delete order #" + orderId + "?")) {
            // If order was open, free the table
            if ("OPEN".equals(order.getStatus())) {
                tableDAO.setTableOccupied(order.getTableId(), false);
            }

            orderDAO.deleteOrder(orderId);
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    /**
     * Main method that starts the program.
     * Handles the case where the database connection fails on startup.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        try {
            MainApp app = new MainApp();
            app.run();
        } catch (DatabaseConnectionException e) {
            System.out.println("Could not start the application.");
            System.out.println("Database connection failed: " + e.getMessage());
            System.out.println("Please make sure MariaDB is running and the connection details are correct.");
        }
    }
}