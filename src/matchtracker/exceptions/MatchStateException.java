package matchtracker.exceptions;

// FEATURE: UNCHECKED exception - extends RuntimeException
// For things the match does not allow, e.g. carding a player already sent off.
public class MatchStateException extends RuntimeException {

    public MatchStateException(String message) {
        super(message);
    }
}
