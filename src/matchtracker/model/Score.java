package matchtracker.model;

// FEATURE: record - the compiler generates the private final fields, the accessors home() and away(),
// equals(), hashCode() and toString(). Records are immutable, so a goal produces a NEW Score.
public record Score(int home, int away) {

    // Compact constructor: validation runs before the fields are assigned
    public Score {
        if (home < 0 || away < 0) {
            throw new IllegalArgumentException("A score cannot be negative: " + home + "-" + away);
        }
    }

    public Score plusGoal(Side side) {
        return side == Side.HOME ? new Score(home + 1, away) : new Score(home, away + 1);
    }

    public Score minusGoal(Side side) {
        return side == Side.HOME ? new Score(home - 1, away) : new Score(home, away - 1);
    }

    public String text() {
        return home + "-" + away;
    }
}
