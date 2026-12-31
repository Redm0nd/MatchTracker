package matchtracker.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import matchtracker.exceptions.MatchStateException;
import matchtracker.model.CardColour;
import matchtracker.model.CardEvent;
import matchtracker.model.GoalEvent;
import matchtracker.model.Half;
import matchtracker.model.MatchEvent;
import matchtracker.model.MatchSummary;
import matchtracker.model.MatchTime;
import matchtracker.model.Phase;
import matchtracker.model.Score;
import matchtracker.model.Side;
import matchtracker.model.StatEvent;
import matchtracker.model.StatType;
import matchtracker.model.Team;

// Keeps the score, the counters, the timeline and the match clock for one match.
public class MatchTracker {

    public static final int BREAK_MINUTES = 15;
    private static final DateTimeFormatter CLOCK_TIME = DateTimeFormatter.ofPattern("HH:mm");

    // FEATURE: encapsulation - all state is private and only changes through the methods below
    private final Team home;
    private final Team away;
    private final Clock clock;
    private final LocalDateTime kickOff;
    private final List<MatchEvent> timeline = new ArrayList<>();
    private Score score = new Score(0, 0);

    private Phase phase = Phase.FIRST_HALF;
    private LocalDateTime halfTimeAt;
    private LocalDateTime secondHalfKickOff;
    private int eventsAtHalfTime;

    // FEATURE: this() - a live match uses the computer's clock
    public MatchTracker(Team home, Team away) {
        this(home, away, Clock.systemDefaultZone());
    }

    // The clock is passed in so the demo can move time forward without waiting.
    // The match kicks off at whatever time the clock shows now.
    public MatchTracker(Team home, Team away, Clock clock) {
        this.home = home;
        this.away = away;
        this.clock = clock;
        this.kickOff = LocalDateTime.now(clock);
    }

    public Team team(Side side) {
        return side == Side.HOME ? home : away;
    }

    public Score getScore() {
        return score;
    }

    public LocalDateTime getKickOff() {
        return kickOff;
    }

    public Phase getPhase() {
        refreshPhase();
        return phase;
    }

    // ------------------------------------------------------------------------------------
    // The match clock (FEATURE: Date API - Clock, LocalDateTime, Duration, DateTimeFormatter)

    // The half-time break is 15 minutes. If nobody types 2h, the second half starts by itself
    // 15 minutes after the half-time whistle.
    private void refreshPhase() {
        if (phase == Phase.HALF_TIME) {
            LocalDateTime breakEnds = halfTimeAt.plusMinutes(BREAK_MINUTES);
            if (!LocalDateTime.now(clock).isBefore(breakEnds)) {
                secondHalfKickOff = breakEnds;
                phase = Phase.SECOND_HALF;
            }
        }
    }

    // The half a typed minute over 45 belongs to
    public Half currentHalf() {
        refreshPhase();
        // FEATURE: switch expression on an enum (several labels per case, no default needed)
        return switch (phase) {
            case FIRST_HALF, HALF_TIME -> Half.FIRST;
            case SECOND_HALF, FULL_TIME -> Half.SECOND;
        };
    }

    // The match time right now, from the clock.
    public MatchTime currentTime() {
        refreshPhase();
        return switch (phase) {
            case FIRST_HALF -> timeIn(Half.FIRST, kickOff);
            case HALF_TIME -> throw new MatchStateException("It is half time. The second half starts at "
                    + halfTimeAt.plusMinutes(BREAK_MINUTES).format(CLOCK_TIME)
                    + " (2h starts it now, @minute makes a late entry)");
            case SECOND_HALF -> timeIn(Half.SECOND, secondHalfKickOff);
            case FULL_TIME -> throw new MatchStateException("The match is over (@minute makes a late entry)");
        };
    }

    // Each half has its own start time, so the break is never counted.
    // Once a half goes past its last minute the result is additional time: 45+1, 45+2...
    private MatchTime timeIn(Half half, LocalDateTime start) {
        long played = Math.max(0, Duration.between(start, LocalDateTime.now(clock)).toMinutes());
        int minute = half.firstMinute() + (int) played;
        return new MatchTime(half, Math.min(minute, half.lastMinute() + MatchTime.MAX_ADDED));
    }

    public String halfTime() {
        refreshPhase();
        if (phase != Phase.FIRST_HALF) {
            throw new MatchStateException("Half time can only be blown during the first half");
        }
        MatchTime whistle = timeIn(Half.FIRST, kickOff);
        phase = Phase.HALF_TIME;
        halfTimeAt = LocalDateTime.now(clock);
        eventsAtHalfTime = timeline.size();
        return "HALF TIME" + addedNote(whistle) + ". " + BREAK_MINUTES + " minute break: the second half starts at "
                + halfTimeAt.plusMinutes(BREAK_MINUTES).format(CLOCK_TIME) + " unless you type 2h first.";
    }

    public String startSecondHalf() {
        refreshPhase();
        if (phase == Phase.SECOND_HALF) {
            throw new MatchStateException("The second half has already started");
        }
        if (phase != Phase.HALF_TIME) {
            throw new MatchStateException("The second half can only start after half time (ht)");
        }
        secondHalfKickOff = LocalDateTime.now(clock);
        phase = Phase.SECOND_HALF;
        long breakTaken = Duration.between(halfTimeAt, secondHalfKickOff).toMinutes();
        return "SECOND HALF under way after a " + breakTaken + " minute break.";
    }

    public String fullTime() {
        refreshPhase();
        if (phase != Phase.SECOND_HALF) {
            throw new MatchStateException("Full time can only be blown during the second half");
        }
        MatchTime whistle = timeIn(Half.SECOND, secondHalfKickOff);
        phase = Phase.FULL_TIME;
        return "FULL TIME" + addedNote(whistle) + ".";
    }

    private static String addedNote(MatchTime whistle) {
        int added = whistle.addedTime();
        return added == 0 ? "" : " after " + added + " min of additional time";
    }

    // ------------------------------------------------------------------------------------
    // Recording events

    public StatEvent record(StatType type, Side side, MatchTime time) {
        var event = new StatEvent(time, side, team(side).getName(), type);
        team(side).add(type);
        timeline.add(event);
        return event;
    }

    // FEATURE: method overloading - same name, different parameter lists.
    // Version 1: a goal where the scorer was not noted.
    public GoalEvent recordGoal(Side side, MatchTime time) {
        return store(new GoalEvent(time, side, team(side).getName()));
    }

    // Version 2: a goal with the scorer's name.
    public GoalEvent recordGoal(Side side, MatchTime time, String scorer) {
        return store(new GoalEvent(time, side, team(side).getName(), scorer));
    }

    private GoalEvent store(GoalEvent goal) {
        score = score.plusGoal(goal.side());
        timeline.add(goal);
        return goal;
    }

    // A second yellow for the same player becomes a red card automatically.
    public CardEvent recordCard(CardColour colour, Side side, int shirtNumber, MatchTime time, String reason) {
        Team team = team(side);
        if (shirtNumber < 1 || shirtNumber > 99) {
            throw new MatchStateException("Shirt numbers run from 1 to 99, not " + shirtNumber);
        }
        if (team.isSentOff(shirtNumber)) {
            throw new MatchStateException(team.getName() + " #" + shirtNumber + " has already been sent off");
        }
        boolean secondYellow = colour == CardColour.YELLOW && team.isCautioned(shirtNumber);
        CardColour shown = secondYellow ? CardColour.RED : colour;

        var card = new CardEvent(time, side, team.getName(), shown, shirtNumber, secondYellow, reason);
        if (shown == CardColour.RED) {
            team.sendOff(shirtNumber);
        } else {
            team.caution(shirtNumber);
        }
        timeline.add(card);
        return card;
    }

    // Removes the last entry and reverses its effect. Returns a description of what was undone.
    public String undo() {
        refreshPhase();
        // A half-time whistle blown by mistake can be undone if nothing has been entered since
        if (phase == Phase.HALF_TIME && timeline.size() == eventsAtHalfTime) {
            phase = Phase.FIRST_HALF;
            halfTimeAt = null;
            return "Half-time whistle cancelled: the first half continues";
        }
        if (timeline.isEmpty()) {
            throw new MatchStateException("Nothing to undo");
        }
        MatchEvent last = timeline.remove(timeline.size() - 1);
        Team team = team(last.side());

        // FEATURE: pattern matching in switch (type patterns and a 'when' guard).
        // MatchEvent is a sealed class, so the compiler knows these cases cover everything:
        // no 'default' is needed, and adding a fourth event type would be a compile error here.
        switch (last) {
            case GoalEvent goal -> score = score.minusGoal(goal.side());
            case CardEvent card when card.colour() == CardColour.RED -> team.removeSendOff(card.shirtNumber());
            case CardEvent card -> team.removeCaution(card.shirtNumber());
            case StatEvent stat -> team.remove(stat.type());
        }
        return "Removed: " + last.timelineLine().strip();
    }

    // ------------------------------------------------------------------------------------
    // Reading the match

    // FEATURE: varargs - adds up any number of stats for one team.
    // Inside the method 'types' is an ordinary array (StatType[]).
    public int total(Side side, StatType... types) {
        int sum = 0;
        for (StatType type : types) {
            sum += team(side).count(type);
        }
        return sum;
    }

    // FEATURE: lambdas - Predicate<T> is a functional interface with one method: boolean test(T t)
    // The result is in match order, so a late entry (@38 typed in the second half) lands in the right place.
    public List<MatchEvent> events(Predicate<MatchEvent> filter) {
        List<MatchEvent> matches = new ArrayList<>();
        for (MatchEvent event : timeline) {
            if (filter.test(event)) {
                matches.add(event);
            }
        }
        // FEATURE: method reference - sort by each event's time(). MatchTime implements Comparable.
        matches.sort(Comparator.comparing(MatchEvent::time));
        return matches;
    }

    // An immutable snapshot of the match as it stands right now
    public MatchSummary snapshot() {
        return new MatchSummary(home.getName(), away.getName(), score,
                home.getCounts(), away.getCounts(), timeline, LocalDateTime.now(clock));
    }
}
