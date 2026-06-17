package exception;

/**
 * Custom exception for invalid user input.
 * Thrown when user enters data that fails validation,
 * such as negative prices, zero quantities, or invalid IDs.
 */
public class InvalidInputException extends Exception {

    /**
     * Constructs an InvalidInputException with a detail message.
     *
     * @param message the error message
     */
    public InvalidInputException(String message) {
        super(message);
    }
}
