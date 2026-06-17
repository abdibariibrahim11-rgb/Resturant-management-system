package exception;
 
/**
 * Custom exception thrown when the database connection fails.
 * Used by DatabaseConnection singleton to signal connection problems.
 */
public class DatabaseConnectionException extends Exception {
 
    public DatabaseConnectionException(String message) {
        super(message);
    }
}
