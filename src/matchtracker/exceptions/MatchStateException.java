package matchtracker.exceptions;

// FEATURE: UNCHECKED exception - extends RuntimeException.
// The compiler does not force callers to catch or declare it.
// Used when something is asked for that the state of the match does not allow,
// e.g. carding a player who has already been sent off, or undo with nothing to undo.
public class MatchStateException extends RuntimeException {

    public MatchStateException(String message) {
        super(message);
    }
}
