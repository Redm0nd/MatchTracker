package matchtracker.model;

// FEATURE: sealed class - only the three classes named after 'permits' may extend it
// FEATURE: inheritance (this is the superclass)
// Events never change once created: every field is final and there are no setters.
public abstract sealed class MatchEvent implements Describable
        permits GoalEvent, CardEvent, StatEvent {

    private final MatchTime time;
    private final Side side;
    private final String teamName;

    protected MatchEvent(MatchTime time, Side side, String teamName) {
        this.time = time;
        this.side = side;
        this.teamName = teamName;
    }

    @Override
    public MatchTime time() {
        return time;
    }

    public Side side() {
        return side;
    }

    public String teamName() {
        return teamName;
    }

    // Base version: just the team. GoalEvent and CardEvent override this and reuse it via super.detail()
    @Override
    public String detail() {
        return teamName;
    }

    @Override
    public String toString() {
        // timelineLine() is the default method from Describable. It calls label() and detail(),
        // and the subclass versions of those run here (polymorphism).
        return timelineLine();
    }
}
