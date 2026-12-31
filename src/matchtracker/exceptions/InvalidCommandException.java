package matchtracker.exceptions;

// FEATURE: CHECKED exception - extends Exception.
// The compiler forces callers to either catch it or declare it with 'throws'.
// Used for typing mistakes during a game, which the user can recover from by typing again.
public class InvalidCommandException extends Exception {

    public InvalidCommandException(String message) {
        super(message);
    }

    // Keeps the original exception (e.g. NumberFormatException) as the cause
    public InvalidCommandException(String message, Throwable cause) {
        super(message, cause);
    }
}
