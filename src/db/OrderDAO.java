package db;

import exception.DatabaseConnectionException;
import exception.OrderNotFoundException;
import model.Order;
import model.OrderItem;
import model.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the orders and order_items tables.
 * Handles all CRUD operations for orders and their associated items.
 * 
 * An Order contains multiple OrderItems, so this DAO manages both tables.
 * Uses prepared statements for all queries to prevent SQL injection.
 */
public class OrderDAO {

    private Connection connection;

    /**
     * Constructor — gets the database connection from the singleton.
     * 
     * @throws DatabaseConnectionException if the connection fails
     */
    public OrderDAO() throws DatabaseConnectionException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // ========================
    //   ORDER CRUD METHODS
    // ========================

    /**
     * CREATE — Adds a new order to the database.
     * 
     * @param order the Order to add
     * @throws OrderNotFoundException if the order cannot be created
     */
    public void addOrder(Order order) throws OrderNotFoundException {
        String sql = "INSERT INTO orders (table_id, total_amount, status) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, order.getTableId());
            stmt.setDouble(2, order.getTotalAmount());
            stmt.setString(3, order.getStatus());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new OrderNotFoundException("Failed to create order: no rows affected.");
            }

            // Get the auto-generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    order.setId(generatedKeys.getInt(1));
                }
            }

            System.out.println("Order #" + order.getId() + " created successfully.");

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error creating order: " + e.getMessage());
        }
    }

    /**
     * READ — Retrieves all orders from the database.
     * 
     * @return a list of all Orders
     * @throws OrderNotFoundException if the query fails
     */
    public List<Order> getAllOrders() throws OrderNotFoundException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = buildOrderFromResultSet(rs);
                // Load the order items for each order
                order.setOrderItems(getOrderItemsByOrderId(order.getId()));
                orders.add(order);
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error retrieving orders: " + e.getMessage());
        }

        return orders;
    }

    /**
     * READ — Retrieves a single order by its ID, including its order items.
     * 
     * @param id the ID of the order to find
     * @return the Order with its items, or null if not found
     * @throws OrderNotFoundException if the query fails
     */
    public Order getOrderById(int id) throws OrderNotFoundException {
        String sql = "SELECT * FROM orders WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Order order = buildOrderFromResultSet(rs);
                    order.setOrderItems(getOrderItemsByOrderId(order.getId()));
                    return order;
                }
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error retrieving order with ID " + id + ": " + e.getMessage());
        }

        return null;
    }

    /**
     * READ — Retrieves all orders for a specific table.
     * 
     * @param tableId the ID of the restaurant table
     * @return a list of Orders for that table
     * @throws OrderNotFoundException if the query fails
     */
    public List<Order> getOrdersByTableId(int tableId) throws OrderNotFoundException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE table_id = ? ORDER BY created_at DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, tableId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = buildOrderFromResultSet(rs);
                    order.setOrderItems(getOrderItemsByOrderId(order.getId()));
                    orders.add(order);
                }
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error retrieving orders for table " + tableId + ": " + e.getMessage());
        }

        return orders;
    }

    /**
     * UPDATE — Updates an existing order (e.g. total amount, status).
     * 
     * @param order the Order with updated fields
     * @throws OrderNotFoundException if the order cannot be updated
     */
    public void updateOrder(Order order) throws OrderNotFoundException {
        String sql = "UPDATE orders SET table_id = ?, total_amount = ?, status = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, order.getTableId());
            stmt.setDouble(2, order.getTotalAmount());
            stmt.setString(3, order.getStatus());
            stmt.setInt(4, order.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new OrderNotFoundException("Order with ID " + order.getId() + " not found.");
            }

            System.out.println("Order #" + order.getId() + " updated successfully.");

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error updating order: " + e.getMessage());
        }
    }

    /**
     * UPDATE — Closes an order by setting its status to "CLOSED".
     * Also recalculates and saves the total amount.
     * 
     * @param orderId the ID of the order to close
     * @throws OrderNotFoundException if the order is not found
     */
    public void closeOrder(int orderId) throws OrderNotFoundException {
        String sql = "UPDATE orders SET status = 'CLOSED' WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new OrderNotFoundException("Order with ID " + orderId + " not found.");
            }

            System.out.println("Order #" + orderId + " closed.");

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error closing order: " + e.getMessage());
        }
    }

    /**
     * DELETE — Removes an order and all its order items from the database.
     * Deletes order_items first (child records) then the order itself (parent).
     * 
     * @param id the ID of the order to delete
     * @throws OrderNotFoundException if the order cannot be deleted
     */
    public void deleteOrder(int id) throws OrderNotFoundException {
        // First delete all order items associated with this order
        String deleteItemsSql = "DELETE FROM order_items WHERE order_id = ?";
        String deleteOrderSql = "DELETE FROM orders WHERE id = ?";

        try {
            // Delete child records first (order_items)
            try (PreparedStatement stmt = connection.prepareStatement(deleteItemsSql)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            // Then delete the parent record (order)
            try (PreparedStatement stmt = connection.prepareStatement(deleteOrderSql)) {
                stmt.setInt(1, id);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected == 0) {
                    throw new OrderNotFoundException("Order with ID " + id + " not found.");
                }
            }

            System.out.println("Order #" + id + " and its items deleted successfully.");

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error deleting order: " + e.getMessage());
        }
    }

    // =============================
    //   ORDER ITEM CRUD METHODS
    // =============================

    /**
     * CREATE — Adds an order item to an existing order.
     * 
     * @param orderItem the OrderItem to add
     * @throws OrderNotFoundException if the order item cannot be added
     */
    public void addOrderItem(OrderItem orderItem) throws OrderNotFoundException {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, orderItem.getOrderId());
            stmt.setInt(2, orderItem.getMenuItemId());
            stmt.setInt(3, orderItem.getQuantity());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new OrderNotFoundException("Failed to add order item: no rows affected.");
            }

            // Get the auto-generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    orderItem.setId(generatedKeys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error adding order item: " + e.getMessage());
        }
    }

    /**
     * READ — Retrieves all order items for a specific order.
     * Also loads the associated MenuItem for each OrderItem using a JOIN query.
     * 
     * @param orderId the ID of the order
     * @return a list of OrderItems for that order
     * @throws OrderNotFoundException if the query fails
     */
    public List<OrderItem> getOrderItemsByOrderId(int orderId) throws OrderNotFoundException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.id, oi.order_id, oi.menu_item_id, oi.quantity, " +
                     "mi.name, mi.price " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "WHERE oi.order_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setMenuItemId(rs.getInt("menu_item_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setMenuItemName(rs.getString("name"));
                    item.setMenuItemPrice(rs.getDouble("price"));
                    items.add(item);
                }
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error retrieving order items: " + e.getMessage());
        }

        return items;
    }

    /**
     * UPDATE — Updates the quantity of an existing order item.
     * 
     * @param orderItemId the ID of the order item
     * @param newQuantity the new quantity
     * @throws OrderNotFoundException if the order item is not found
     */
    public void updateOrderItemQuantity(int orderItemId, int newQuantity) throws OrderNotFoundException {
        String sql = "UPDATE order_items SET quantity = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, orderItemId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new OrderNotFoundException("Order item with ID " + orderItemId + " not found.");
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error updating order item: " + e.getMessage());
        }
    }

    /**
     * DELETE — Removes an order item from an order.
     * 
     * @param orderItemId the ID of the order item to delete
     * @throws OrderNotFoundException if the order item is not found
     */
    public void deleteOrderItem(int orderItemId) throws OrderNotFoundException {
        String sql = "DELETE FROM order_items WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderItemId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new OrderNotFoundException("Order item with ID " + orderItemId + " not found.");
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error deleting order item: " + e.getMessage());
        }
    }

    /**
     * UTILITY — Calculates the total amount for an order based on its items.
     * Uses a SQL query with JOIN to sum up (price * quantity) for all items.
     * 
     * @param orderId the ID of the order
     * @return the calculated total amount
     * @throws OrderNotFoundException if the calculation fails
     */
    public double calculateOrderTotal(int orderId) throws OrderNotFoundException {
        String sql = "SELECT SUM(mi.price * oi.quantity) AS total " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "WHERE oi.order_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }

        } catch (SQLException e) {
            throw new OrderNotFoundException("Error calculating order total: " + e.getMessage());
        }

        return 0.0;
    }

    // ========================
    //     HELPER METHODS
    // ========================

    /**
     * Helper — builds an Order object from a ResultSet row.
     * 
     * @param rs the ResultSet positioned at the current row
     * @return an Order object
     * @throws SQLException if there's an error reading the ResultSet
     */
    private Order buildOrderFromResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setTableId(rs.getInt("table_id"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        return order;
    }
}
