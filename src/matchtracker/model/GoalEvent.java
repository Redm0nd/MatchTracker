package matchtracker.model;

// FEATURE: inheritance - GoalEvent IS-A MatchEvent
// 'final' because a sealed class's subclasses must be final, sealed or non-sealed
public final class GoalEvent extends MatchEvent {

    private final String scorer;

    // FEATURE: this() - a goal recorded without a scorer reuses the full constructor
    public GoalEvent(MatchTime time, Side side, String teamName) {
        this(time, side, teamName, "scorer not recorded");
    }

    public GoalEvent(MatchTime time, Side side, String teamName, String scorer) {
        // FEATURE: super() - calls the SUPERCLASS constructor. It must be the first statement.
        super(time, side, teamName);
        this.scorer = scorer;
    }

    public String scorer() {
        return scorer;
    }

    // FEATURE: overriding
    @Override
    public String label() {
        return "GOAL";
    }

    // FEATURE: super. - runs the SUPERCLASS version of the method, then adds to the result
    @Override
    public String detail() {
        return super.detail() + " - " + scorer;
    }
}
