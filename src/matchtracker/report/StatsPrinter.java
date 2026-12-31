package matchtracker.report;

import java.util.List;

import matchtracker.model.CardColour;
import matchtracker.model.CardEvent;
import matchtracker.model.Half;
import matchtracker.model.MatchEvent;
import matchtracker.model.MatchSummary;
import matchtracker.model.Side;
import matchtracker.model.StatType;

// Builds the text for the stats table and the timeline.
public final class StatsPrinter {

    private static final int WIDTH = 48;

    private StatsPrinter() {
        // utility class - no objects needed
    }

    // FEATURE: StringBuilder - one mutable buffer instead of creating a new String on every +
    public static String table(MatchSummary summary) {
        var text = new StringBuilder();
        String rule = "-".repeat(WIDTH);

        text.append(rule).append('\n');
        row(text, summary.getHomeName(), "", summary.getAwayName());
        text.append(rule).append('\n');
        row(text, summary.getScore().home(), "Goals", summary.getScore().away());
        for (StatType type : StatType.values()) {
            row(text, summary.count(Side.HOME, type), type.label(), summary.count(Side.AWAY, type));
        }
        row(text, cards(summary, Side.HOME, CardColour.YELLOW), "Yellow cards", cards(summary, Side.AWAY, CardColour.YELLOW));
        row(text, cards(summary, Side.HOME, CardColour.RED), "Red cards", cards(summary, Side.AWAY, CardColour.RED));
        text.append(rule);
        return text.toString();
    }

    public static String timeline(List<MatchEvent> events) {
        if (events.isEmpty()) {
            return "No events yet";
        }
        var text = new StringBuilder();
        Half previous = null;
        for (MatchEvent event : events) {
            // A divider where the list moves from first-half events to second-half events
            Half half = event.time().half();
            if (previous == Half.FIRST && half == Half.SECOND) {
                text.append("        ---- half time ----\n");
            }
            previous = half;
            // Polymorphism: each event prints itself through its own label() and detail()
            text.append(event.timelineLine()).append('\n');
        }
        // remove the final newline
        text.setLength(text.length() - 1);
        return text.toString();
    }

    private static void row(StringBuilder text, Object left, String label, Object right) {
        text.append(String.format("%-16s%-16s%16s%n", left, label, right));
    }

    private static int cards(MatchSummary summary, Side side, CardColour colour) {
        int count = 0;
        for (MatchEvent event : summary.getEvents()) {
            // FEATURE: pattern matching for instanceof - tests the type and gives a typed variable
            if (event instanceof CardEvent card && card.side() == side && card.colour() == colour) {
                count++;
            }
        }
        return count;
    }
}
