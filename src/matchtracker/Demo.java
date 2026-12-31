package matchtracker;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;

import matchtracker.java27.Java27Features;
import matchtracker.model.CardEvent;
import matchtracker.model.Describable;
import matchtracker.model.GoalEvent;
import matchtracker.model.Half;
import matchtracker.model.MatchEvent;
import matchtracker.model.MatchSummary;
import matchtracker.model.MatchTime;
import matchtracker.model.Score;
import matchtracker.model.Side;
import matchtracker.model.StatType;
import matchtracker.model.Team;
import matchtracker.service.MatchConsole;
import matchtracker.service.MatchTracker;

// Runs every user story in order with sample data. Each story prints its own heading.
// Lines starting with ">" are commands, exactly as they would be typed during a game.
// Lines in (brackets) show the demo clock being moved forward.
public final class Demo {

    private static final DateTimeFormatter CLOCK_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Demo() {
    }

    public static void run() {
        // FEATURE: LVTI (local variable type inference) - the compiler works out the type from
        // the right-hand side. 'var' only works for local variables that are initialised.
        var home = new Team("Liffey Rovers");            // one-argument constructor -> this(...)
        var away = new Team("Kildare Town", "ktfc");     // two-argument constructor
        var clock = new DemoClock(LocalDateTime.of(2027, 2, 19, 19, 45), ZoneId.of("Europe/Dublin"));
        var tracker = new MatchTracker(home, away, clock);
        var console = new MatchConsole(tracker);

        story1Setup(tracker, home, away);
        story2Stats(console, clock);
        story3Goals(console, tracker);
        story4HalfTime(console, clock);
        story5Cards(console);
        story6BadInput(console);
        story7Undo(console);
        story8StatsTable(console, tracker);
        story9Snapshot(console, tracker, clock);
        story10Timeline(console);
        story11Filters(tracker);
        story12Java27(tracker);
    }

    // ---------------------------------------------------------------------------------------
    static void story1Setup(MatchTracker tracker, Team home, Team away) {
        heading("US1  Set up a match",
                "classes, this() v this., LVTI, enums, Date API");

        System.out.println("Home: " + home + "   <- code made by this(name, defaultCode(name))");
        System.out.println("Away: " + away + "   <- code passed in to the two-argument constructor");

        // FEATURE: Date API
        LocalDateTime kickOff = tracker.getKickOff();
        var format = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'at' HH:mm", Locale.ENGLISH);
        DayOfWeek day = kickOff.getDayOfWeek();
        System.out.println("Kick-off: " + kickOff.format(format) + " (weekend game? "
                + (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) + ")");
        System.out.println("Earliest full time: " + kickOff.plusMinutes(45 + MatchTracker.BREAK_MINUTES + 45).format(CLOCK_TIME)
                + " (LocalDateTime is immutable: plusMinutes returns a new object)");

        // FEATURE: enums - values() gives an array of every constant
        System.out.print("Stats that can be tracked: ");
        for (StatType type : StatType.values()) {
            System.out.print(type.code() + " ");
        }
        System.out.println();
        System.out.println("Phase: " + tracker.getPhase());
    }

    // ---------------------------------------------------------------------------------------
    static void story2Stats(MatchConsole console, DemoClock clock) {
        heading("US2  Record free kicks, throw-ins, corners and other stats as they happen",
                "String, arrays, records, sealed interface, switch expressions, pattern matching, encapsulation");

        System.out.println("With no @minute the time comes from the match clock:");
        pass(clock, Duration.ofSeconds(150));
        type(console, "fk home");
        pass(clock, Duration.ofSeconds(70));
        type(console, "throw away");

        System.out.println("With @minute the time is typed, for entries made a little late:");
        type(console, "throw away @6");
        type(console, "corner home @9");
        type(console, "shot home @9");
        type(console, "foul away @11");
        type(console, "fk home @11");
        type(console, "throw home @13");
        type(console, "gk away @14");
        type(console, "OFFSIDE Home @17");
        System.out.println("Each line is split into words (String), turned into a Command record by the parser,");
        System.out.println("then run by a switch with record patterns. The counters live in a private int[] on Team.");
    }

    // ---------------------------------------------------------------------------------------
    static void story3Goals(MatchConsole console, MatchTracker tracker) {
        heading("US3  Record goals and keep the score",
                "method overloading, this(), records");

        type(console, "goal home D. Farrell @21");    // recordGoal(side, time, scorer)
        type(console, "goal away @34");               // recordGoal(side, time) - the overload

        // Score is a record: accessors, equals() and toString() are generated
        Score score = tracker.getScore();
        System.out.println("Record toString(): " + score);
        System.out.println("Record accessors:  home()=" + score.home() + " away()=" + score.away());
        System.out.println("Record equals():   " + score.equals(new Score(1, 1)));
    }

    // ---------------------------------------------------------------------------------------
    static void story4HalfTime(MatchConsole console, DemoClock clock) {
        heading("US4  Handle additional time and the 15 minute half-time break",
                "Date API (Clock, Duration, LocalDateTime), enums, records, unchecked exception");

        System.out.println("Once the first half passes 45 minutes the clock shows additional time:");
        pass(clock, Duration.ofSeconds(43 * 60));
        type(console, "corner away");
        type(console, "ht");

        System.out.println("During the break the clock is stopped, so an entry with no @minute is refused:");
        pass(clock, Duration.ofMinutes(5));
        type(console, "throw home");
        System.out.println("A late entry for first-half additional time can still be typed:");
        type(console, "foul home @45+1");

        System.out.println("15 minutes after the whistle the second half starts by itself at 46'");
        System.out.println("(typing 2h starts it early or late instead):");
        pass(clock, Duration.ofSeconds(10 * 60 + 20));
        type(console, "throw home");
        pass(clock, Duration.ofMinutes(5));
        type(console, "fk away");
        System.out.println("MatchTime is a record of (half, minute): minute 47 of the first half prints as 45+2',");
        System.out.println("minute 47 of the second half prints as 47'.");
    }

    // ---------------------------------------------------------------------------------------
    static void story5Cards(MatchConsole console) {
        heading("US5  Record yellow and red cards (a second yellow becomes a red)",
                "inheritance, super(), List/ArrayList");

        type(console, "yellow away 8 dissent @38");     // typed late: 38 is always the first half
        type(console, "yellow home 4 @52");
        type(console, "yellow away 8 late tackle @61");
        type(console, "red home 10 violent conduct @70");
        type(console, "cards");
    }

    // ---------------------------------------------------------------------------------------
    static void story6BadInput(MatchConsole console) {
        heading("US6  Cope with typing mistakes and impossible events",
                "checked and unchecked exceptions");

        System.out.println("CHECKED - InvalidCommandException extends Exception. parse() declares it with");
        System.out.println("'throws', so the compiler forces the console to catch it:");
        type(console, "penalty home");
        type(console, "fk middle");
        type(console, "yellow home captain");
        type(console, "corner home @x1");
        type(console, "corner home @60+2");

        System.out.println("UNCHECKED - MatchStateException extends RuntimeException. Nothing has to declare it:");
        type(console, "yellow away 8 @75");
        type(console, "fk home @200");
        type(console, "ht");
    }

    // ---------------------------------------------------------------------------------------
    static void story7Undo(MatchConsole console) {
        heading("US7  Undo the last entry",
                "sealed classes, pattern matching in switch");

        type(console, "goal away @80");
        type(console, "undo");
        type(console, "shot home @81");
        type(console, "undo");
        System.out.println("undo() switches over the sealed MatchEvent class (GoalEvent, CardEvent, StatEvent)");
        System.out.println("to work out what has to be reversed: the score, a card or a counter.");
    }

    // ---------------------------------------------------------------------------------------
    static void story8StatsTable(MatchConsole console, MatchTracker tracker) {
        heading("US8  Show the live stats",
                "StringBuilder, varargs, arrays");

        type(console, "stats");

        // varargs: the same method takes one stat, three stats or none
        System.out.println("Home throw-ins          (1 argument):  " + tracker.total(Side.HOME, StatType.THROW_IN));
        System.out.println("Home set pieces         (3 arguments): "
                + tracker.total(Side.HOME, StatType.FREE_KICK, StatType.CORNER, StatType.THROW_IN));
        System.out.println("Away restarts           (4 arguments): "
                + tracker.total(Side.AWAY, StatType.FREE_KICK, StatType.CORNER, StatType.THROW_IN, StatType.GOAL_KICK));
        System.out.println("Nothing asked for       (0 arguments): " + tracker.total(Side.AWAY));
    }

    // ---------------------------------------------------------------------------------------
    static void story9Snapshot(MatchConsole console, MatchTracker tracker, DemoClock clock) {
        heading("US9  Take a snapshot that later events cannot change",
                "custom immutable type, defensive copying, call-by-value");

        MatchSummary snapshot = tracker.snapshot();
        int cornersBefore = snapshot.count(Side.AWAY, StatType.CORNER);
        int eventsBefore = snapshot.getEvents().size();

        type(console, "corner away @85");
        type(console, "goal home J. Molloy @90+3");
        pass(clock, Duration.ofMinutes(43));
        type(console, "ft");

        System.out.println("Snapshot:  score " + snapshot.getScore().text() + ", away corners "
                + snapshot.count(Side.AWAY, StatType.CORNER) + " (was " + cornersBefore + "), events "
                + snapshot.getEvents().size() + " (was " + eventsBefore + ")");
        System.out.println("Live:      score " + tracker.getScore().text() + ", away corners "
                + tracker.total(Side.AWAY, StatType.CORNER) + ", events " + tracker.events(event -> true).size());

        // Defensive copy OUT: changing the array the getter returns does not touch the snapshot
        int[] counts = snapshot.getHomeCounts();
        counts[StatType.FREE_KICK.ordinal()] = 99;
        System.out.println("After setting 99 in the returned array, snapshot home free kicks: "
                + snapshot.count(Side.HOME, StatType.FREE_KICK));
        try {
            snapshot.getEvents().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Could not clear the snapshot's events: the list is unmodifiable");
        }

        // Java is ALWAYS call-by-value: a method receives a COPY of whatever the variable holds.
        // 1. Primitive: the copy is the number itself, so the caller's variable cannot change.
        int goals = 2;
        tryToChange(goals);
        System.out.println("Primitive after tryToChange(goals): " + goals + " (unchanged)");

        // 2. Object: the copy is the REFERENCE. Pointing the copy at a new object does nothing here.
        var scratch = new Team("Scratch XI");
        tryToReplace(scratch);
        System.out.println("Reference after tryToReplace(scratch): " + scratch.getName() + " (still the same object)");

        // 3. ...but the copied reference points at the SAME object, so the object can be mutated.
        //    This is why MatchSummary and Team.getCounts() make defensive copies.
        addCorner(scratch);
        System.out.println("Corners after addCorner(scratch): " + scratch.count(StatType.CORNER)
                + " (the same object was changed)");
    }

    static void tryToChange(int goals) {
        goals = 0;
    }

    static void tryToReplace(Team team) {
        team = new Team("Somebody Else");
    }

    static void addCorner(Team team) {
        team.add(StatType.CORNER);
    }

    // ---------------------------------------------------------------------------------------
    static void story10Timeline(MatchConsole console) {
        heading("US10 Show the match timeline",
                "interfaces (default/static/private methods), overriding, polymorphism, super.");

        type(console, "timeline");

        System.out.println("Every line is printed by timelineLine(), a DEFAULT method on the Describable interface.");
        System.out.println("It calls label() and detail(), which each event class overrides (polymorphism).");
        System.out.println("GoalEvent and CardEvent build on the parent text with super.detail().");
        // A STATIC interface method is called on the interface name
        System.out.println("Static interface method Describable.stamp(...) -> \""
                + Describable.stamp(new MatchTime(Half.FIRST, 7)) + "\"");
    }

    // ---------------------------------------------------------------------------------------
    static void story11Filters(MatchTracker tracker) {
        heading("US11 Filter the timeline",
                "lambdas (Predicate), final / effectively final, method references");

        // A lambda is an implementation of a functional interface. Predicate<T> has boolean test(T).
        Predicate<MatchEvent> isCard = event -> event instanceof CardEvent;
        Predicate<MatchEvent> isGoal = event -> event instanceof GoalEvent;

        // EFFECTIVELY FINAL: 'side' is not declared final but it is never reassigned,
        // so the lambda is allowed to use it.
        var side = Side.AWAY;
        Predicate<MatchEvent> forSide = event -> event.side() == side;
        // side = Side.HOME;
        // ^ Uncommenting that line gives: "local variables referenced from a lambda expression
        //   must be final or effectively final". The lambda captures the VALUE of the variable,
        //   so Java does not allow the variable to change afterwards.

        // FINAL: declared final explicitly, so it can also be used inside a lambda.
        final Half first = Half.FIRST;
        Predicate<MatchEvent> firstHalf = event -> event.time().half() == first;
        Predicate<MatchEvent> additionalTime = event -> event.time().addedTime() > 0;

        show("Goals", tracker.events(isGoal));
        // Predicates can be combined with and(), or(), negate()
        show("Away team cards", tracker.events(isCard.and(forSide)));
        show("Second-half goals and cards", tracker.events(firstHalf.negate().and(isGoal.or(isCard))));
        show("Anything in additional time", tracker.events(additionalTime));

        // METHOD REFERENCES: shorthand for a lambda that only calls one existing method
        Function<MatchEvent, String> teamOf = MatchEvent::teamName;     // instance method of a parameter
        Function<MatchTime, String> stampOf = Describable::stamp;       // static method
        Function<String, Team> newTeam = Team::new;                     // constructor
        MatchEvent firstGoal = tracker.events(isGoal).get(0);
        System.out.println("MatchEvent::teamName  -> " + teamOf.apply(firstGoal));
        System.out.println("Describable::stamp    -> \"" + stampOf.apply(new MatchTime(Half.SECOND, 93)) + "\"");
        System.out.println("Team::new             -> " + newTeam.apply("Barrow United"));
        System.out.println("System.out::println   -> (a method of one particular object)");
        tracker.events(isGoal).forEach(System.out::println);
    }

    private static void show(String title, List<MatchEvent> events) {
        System.out.println(title + ":");
        for (MatchEvent event : events) {
            System.out.println("  " + event.timelineLine());
        }
    }

    // ---------------------------------------------------------------------------------------
    static void story12Java27(MatchTracker tracker) {
        heading("US12 Java 27 preview features",
                "JEP 532 primitive types in patterns, instanceof and switch; JEP 531 lazy constants");

        System.out.println("Running on Java " + Runtime.version().feature());

        System.out.println("switch on an int with a constant, type patterns and guards:");
        for (MatchEvent event : tracker.events(e -> e instanceof GoalEvent || e.time().addedTime() > 0)) {
            System.out.printf("  %6s %-10s -> %s%n", event.time().text(), event.label(),
                    Java27Features.stoppageNote(event.time().addedTime()));
        }

        System.out.println("instanceof with a primitive type (each team's share of a stat):");
        int homeThrows = tracker.total(Side.HOME, StatType.THROW_IN);
        int awayThrows = tracker.total(Side.AWAY, StatType.THROW_IN);
        int homeCorners = tracker.total(Side.HOME, StatType.CORNER);
        int awayCorners = tracker.total(Side.AWAY, StatType.CORNER);
        System.out.println("  Away throw-ins (" + awayThrows + " of " + (homeThrows + awayThrows) + "): "
                + Java27Features.shareText(awayThrows, homeThrows + awayThrows));
        System.out.println("  Home corners   (" + homeCorners + " of " + (homeCorners + awayCorners) + "): "
                + Java27Features.shareText(homeCorners, homeCorners + awayCorners));

        System.out.println("switch on a boolean:");
        for (MatchEvent event : tracker.events(e -> e instanceof CardEvent)) {
            if (event instanceof CardEvent card && card.label().equals("RED")) {
                System.out.println("  " + card.teamName() + " #" + card.shirtNumber() + " -> "
                        + Java27Features.redCardType(card.secondYellow()));
            }
        }

        System.out.println("LazyConstant - first call:");
        System.out.println(Java27Features.helpText());
        System.out.println("LazyConstant - second call (no 'building' message this time): "
                + Java27Features.helpText().length() + " characters");
    }

    // ---------------------------------------------------------------------------------------
    private static void type(MatchConsole console, String line) {
        System.out.println("> " + line);
        console.handle(line);
    }

    private static void pass(DemoClock clock, Duration amount) {
        clock.advance(amount);
        long minutes = amount.toMinutes();
        long seconds = amount.minusMinutes(minutes).toSeconds();
        System.out.println("   (" + (minutes > 0 ? minutes + " min " : "") + (seconds > 0 ? seconds + " sec " : "")
                + "pass, the clock now says " + LocalDateTime.now(clock).format(CLOCK_TIME) + ")");
    }

    private static void heading(String title, String features) {
        System.out.println();
        System.out.println("=".repeat(100));
        System.out.println(title);
        System.out.println("Features: " + features);
        System.out.println("=".repeat(100));
    }
}
