package matchtracker.model;

// A free kick, throw-in, corner and so on.
public final class StatEvent extends MatchEvent {

    private final StatType type;

    public StatEvent(MatchTime time, Side side, String teamName, StatType type) {
        super(time, side, teamName);
        this.type = type;
    }

    public StatType type() {
        return type;
    }

    @Override
    public String label() {
        return type.name().replace('_', ' ');
    }

    // detail() is NOT overridden here, so the inherited MatchEvent version is used.
}
