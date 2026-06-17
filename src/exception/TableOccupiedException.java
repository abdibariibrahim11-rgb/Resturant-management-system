package exception;
 
/**
 * Custom exception thrown when a table operation fails.
 * For example: trying to seat customers at an already occupied table,
 * or trying to delete a table that doesn't exist.
 */
public class TableOccupiedException extends Exception {
 
    public TableOccupiedException(String message) {
        super(message);
    }
}