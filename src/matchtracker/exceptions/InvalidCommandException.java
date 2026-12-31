package matchtracker.exceptions;

// FEATURE: CHECKED exception - extends Exception
// For typing mistakes, which the user can fix by typing again.
public class InvalidCommandException extends Exception {

    public InvalidCommandException(String message) {
        super(message);
    }

    // Keeps the original exception (e.g. NumberFormatException) as the cause
    public InvalidCommandException(String message, Throwable cause) {
        super(message, cause);
    }
}
