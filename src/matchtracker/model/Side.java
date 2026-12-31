package matchtracker.model;

// FEATURE: enum
public enum Side {
    HOME, AWAY;

    // Turns what the user typed into a Side. Returns null if it is neither.
    public static Side fromText(String text) {
        // FEATURE: switch expression (on a String, several labels per case)
        return switch (text.toLowerCase()) {
            case "home", "h" -> HOME;
            case "away", "a" -> AWAY;
            default -> null;
        };
    }
}
