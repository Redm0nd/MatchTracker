package matchtracker.model;

import matchtracker.exceptions.MatchStateException;

// FEATURE: record
// A point in the match. The half is needed as well as the minute because of additional time:
// minute 47 of the FIRST half is 45+2', but minute 47 of the SECOND half is just 47'.
public record MatchTime(Half half, int minute) implements Comparable<MatchTime> {

    public static final int MAX_ADDED = 30;

    // Compact constructor: validation runs before the fields are assigned
    public MatchTime {
        if (half == null) {
            throw new MatchStateException("A match time needs a half");
        }
        if (minute < half.firstMinute() || minute > half.lastMinute() + MAX_ADDED) {
            throw new MatchStateException("The " + half.name().toLowerCase() + " half runs from minute "
                    + half.firstMinute() + " to " + half.lastMinute() + "+" + MAX_ADDED + ", not " + minute);
        }
    }

    // Minutes of additional (stoppage) time, or 0 in normal time
    public int addedTime() {
        return Math.max(0, minute - half.lastMinute());
    }

    // "27'" in normal time, "45+2'" or "90+3'" in additional time
    public String text() {
        if (addedTime() > 0) {
            return half.lastMinute() + "+" + addedTime() + "'";
        }
        return minute + "'";
    }

    // Lets events be sorted into match order: all of the first half (including 45+2')
    // comes before the second half.
    @Override
    public int compareTo(MatchTime other) {
        if (half != other.half) {
            return half.compareTo(other.half);
        }
        return Integer.compare(minute, other.minute);
    }
}
