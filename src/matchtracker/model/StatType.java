package matchtracker.model;

// FEATURE: enum (with fields, a constructor and methods)
// Each stat has the short code typed during the game and the label shown in the stats table.
public enum StatType {
    FREE_KICK("fk", "Free kicks"),
    THROW_IN("throw", "Throw-ins"),
    CORNER("corner", "Corners"),
    GOAL_KICK("gk", "Goal kicks"),
    OFFSIDE("offside", "Offsides"),
    SHOT("shot", "Shots"),
    FOUL("foul", "Fouls committed");

    private final String code;
    private final String label;

    // enum constructors are implicitly private
    StatType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    // Finds the stat for a typed code. Returns null if there is none.
    public static StatType fromCode(String code) {
        // values() returns an array of all the constants
        for (StatType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
