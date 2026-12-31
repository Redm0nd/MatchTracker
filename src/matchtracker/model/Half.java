package matchtracker.model;

// FEATURE: enum (with fields)
// The two halves of a match and the minutes of normal time each one covers.
public enum Half {
    FIRST(1, 45),
    SECOND(46, 90);

    private final int firstMinute;
    private final int lastMinute;

    Half(int firstMinute, int lastMinute) {
        this.firstMinute = firstMinute;
        this.lastMinute = lastMinute;
    }

    public int firstMinute() {
        return firstMinute;
    }

    public int lastMinute() {
        return lastMinute;
    }
}
