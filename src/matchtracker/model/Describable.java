package matchtracker.model;

// FEATURE: interface
// FEATURE: private, default and static interface methods
public interface Describable {

    // abstract methods - every implementing class must supply these
    MatchTime time();

    String label();

    String detail();

    // DEFAULT method: inherited by every implementing class, can be overridden
    default String timelineLine() {
        return stamp(time()) + padded(label()) + detail();
    }

    // STATIC method: belongs to the interface itself, called as Describable.stamp(...)
    static String stamp(MatchTime time) {
        return rightAligned(time.text()) + "  ";
    }

    // PRIVATE method: a helper for the default method above, hidden from implementing classes
    private String padded(String text) {
        return String.format("%-12s", text);
    }

    // PRIVATE STATIC method: a helper for the static method above
    private static String rightAligned(String text) {
        return String.format("%6s", text);
    }
}
