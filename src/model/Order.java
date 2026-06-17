package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer order in the restaurant.
 * An order is linked to a restaurant table and contains
 * a list of OrderItem objects.
 * This class implements Billable so it can calculate
 * the total amount of the order.
 */
public class Order implements Billable {

    private int id;
    private int tableId;
    private double totalAmount;
    private String status;
    private Timestamp createdAt;
    private List<OrderItem> orderItems;

    /**
     * Default constructor.
     * Initializes the order items list.
     */
    public Order() {
        this.orderItems = new ArrayList<>();
    }

    /**
     * Returns the order id.
     *
     * @return the order id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the order id.
     *
     * @param id the order id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the table id linked to this order.
     *
     * @return the table id
     */
    public int getTableId() {
        return tableId;
    }

    /**
     * Sets the table id linked to this order.
     *
     * @param tableId the table id
     */
    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    /**
     * Returns the total amount stored for this order.
     *
     * @return the total amount
     */
    public double getTotalAmount() {
        return totalAmount;
    }

    /**
     * Sets the total amount for this order.
     *
     * @param totalAmount the total amount
     */
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Returns the order status.
     *
     * @return the status, such as OPEN or CLOSED
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the order status.
     *
     * @param status the order status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the timestamp when the order was created.
     *
     * @return the creation timestamp
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp of the order.
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the list of items in this order.
     *
     * @return the order items list
     */
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    /**
     * Sets the list of items for this order.
     *
     * @param orderItems the list of order items
     */
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    /**
     * Calculates the total value of the order
     * by multiplying item price by quantity for each order item.
     * It also updates the totalAmount field in memory.
     *
     * @return the calculated total
     */
    @Override
    public double calculateTotal() {
        double total = 0.0;

        for (OrderItem item : orderItems) {
            total += item.getMenuItemPrice() * item.getQuantity();
        }

        this.totalAmount = total;
        return total;
    }
}