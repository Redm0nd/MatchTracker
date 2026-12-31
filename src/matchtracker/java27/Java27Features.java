package matchtracker.java27;

import matchtracker.model.StatType;

// Java 27 preview features. Needs --enable-preview to compile and to run.
public final class Java27Features {

    private Java27Features() {
    }

    // JEP 532: primitive types in patterns, instanceof and switch (preview)
    // 1. switch on an int with a constant, a type pattern and a guard
    public static String stoppageNote(int addedMinutes) {
        return switch (addedMinutes) {
            case 0 -> "normal time";
            case int added when added <= 3 -> "additional time, +" + added + " (a short stoppage)";
            case int added -> "additional time, +" + added + " (a long stoppage)";
        };
    }

    // 2. instanceof with a primitive: true only if the value fits with nothing lost
    public static String shareText(int part, int total) {
        double share = total == 0 ? 0 : 100.0 * part / total;
        if (share instanceof int whole) {
            return whole + "% exactly (the double fits in an int with nothing lost)";
        }
        return String.format("%.1f%% (not a whole number, so it is not an int)", share);
    }

    // 3. switch now accepts boolean (and long, float, double), which older Java rejected.
    public static String redCardType(boolean secondYellow) {
        return switch (secondYellow) {
            case true -> "sent off for two cautions";
            case false -> "straight red card";
        };
    }

    // JEP 531: Lazy Constants (preview)
    // Built the first time get() is called, then never again.
    private static final LazyConstant<String> HELP = LazyConstant.of(Java27Features::buildHelp);

    private static String buildHelp() {
        System.out.println("  (building the help text - this line prints once only)");
        var text = new StringBuilder("Commands (add @minute to override the clock: fk home @27, goal away @45+2)\n");
        for (StatType type : StatType.values()) {
            text.append(String.format("  %-32s %s%n", type.code() + " <home|away>", type.label()));
        }
        text.append(String.format("  %-32s %s%n", "goal <home|away> [scorer]", "Goal"));
        text.append(String.format("  %-32s %s%n", "yellow <home|away> <no> [why]", "Yellow card (a second one becomes red)"));
        text.append(String.format("  %-32s %s%n", "red <home|away> <no> [why]", "Red card"));
        text.append(String.format("  %-32s %s%n", "ht | 2h | ft", "Half time, second half kicks off, full time"));
        text.append("  stats | timeline | cards | undo | help | quit");
        return text.toString();
    }

    public static String helpText() {
        return HELP.get();
    }
}
