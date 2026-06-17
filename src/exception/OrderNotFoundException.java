package exception;
 
/**
 * Custom exception thrown when an order operation fails.
 * For example: trying to find an order that doesn't exist,
 * or failing to create/update/delete an order.
 */
public class OrderNotFoundException extends Exception {
 
    public OrderNotFoundException(String message) {
        super(message);
    }
}
 