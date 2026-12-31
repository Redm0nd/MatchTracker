package matchtracker.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

// FEATURE: custom immutable type
// final class, private final fields, no setters, copies in and out
public final class MatchSummary {

    private final String homeName;          // String is immutable
    private final String awayName;
    private final Score score;              // a record of two ints
    private final int[] homeCounts;         // arrays are always mutable -> copy in and out
    private final int[] awayCounts;
    private final List<MatchEvent> events;  // copy in, stored as an unmodifiable list
    private final LocalDateTime takenAt;    // LocalDateTime is immutable

    public MatchSummary(String homeName, String awayName, Score score,
                        int[] homeCounts, int[] awayCounts, List<MatchEvent> events, LocalDateTime takenAt) {
        this.homeName = Objects.requireNonNull(homeName);
        this.awayName = Objects.requireNonNull(awayName);
        this.score = Objects.requireNonNull(score);
        // FEATURE: defensive copying (in)
        this.homeCounts = homeCounts.clone();
        this.awayCounts = awayCounts.clone();
        this.events = List.copyOf(events);
        this.takenAt = Objects.requireNonNull(takenAt);
    }

    public String getHomeName() {
        return homeName;
    }

    public String getAwayName() {
        return awayName;
    }

    public Score getScore() {
        return score;
    }

    public int count(Side side, StatType type) {
        return side == Side.HOME ? homeCounts[type.ordinal()] : awayCounts[type.ordinal()];
    }

    // FEATURE: defensive copying (out) - the caller gets a copy of the array
    public int[] getHomeCounts() {
        return homeCounts.clone();
    }

    public int[] getAwayCounts() {
        return awayCounts.clone();
    }

    // Safe to return directly: List.copyOf produced an unmodifiable list of immutable events
    public List<MatchEvent> getEvents() {
        return events;
    }

    public LocalDateTime getTakenAt() {
        return takenAt;
    }
}
