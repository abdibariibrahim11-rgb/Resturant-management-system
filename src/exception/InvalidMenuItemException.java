package exception;
 
/**
 * Custom exception thrown when a menu item operation fails.
 * For example: adding a menu item with invalid data, or trying to
 * update/delete a menu item that doesn't exist.
 */
public class InvalidMenuItemException extends Exception {
 
    public InvalidMenuItemException(String message) {
        super(message);
    }
}
 