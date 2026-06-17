package model;

/**
 * Billable interface for objects that can calculate a total amount.
 * In this project, Order implements this interface to calculate
 * the total price of all items included in the order.
 */
public interface Billable {

    /**
     * Calculates the total amount.
     *
     * @return the total calculated value
     */
    double calculateTotal();
}