package matchtracker.service;

import java.util.Scanner;

import matchtracker.commands.Command;
import matchtracker.commands.Command.Quit;
import matchtracker.commands.Command.RecordCard;
import matchtracker.commands.Command.RecordGoal;
import matchtracker.commands.Command.RecordStat;
import matchtracker.commands.Command.Show;
import matchtracker.commands.Command.Undo;
import matchtracker.commands.Command.View;
import matchtracker.commands.Command.Whistle;
import matchtracker.commands.CommandParser;
import matchtracker.exceptions.InvalidCommandException;
import matchtracker.exceptions.MatchStateException;
import matchtracker.java27.Java27Features;
import matchtracker.model.CardEvent;
import matchtracker.model.MatchTime;
import matchtracker.model.Phase;
import matchtracker.model.Side;
import matchtracker.model.StatType;
import matchtracker.report.StatsPrinter;

// Reads commands, runs them against the tracker and prints the result.
public class MatchConsole {

    private final MatchTracker tracker;
    private final CommandParser parser;

    public MatchConsole(MatchTracker tracker) {
        this.tracker = tracker;
        // FEATURE: method references - the parser asks the tracker for the match time when none
        // is typed, and for the half being played when a typed minute is over 45
        this.parser = new CommandParser(tracker::currentTime, tracker::currentHalf);
    }

    // Interactive mode: keeps reading lines until 'quit'
    public void run(Scanner input) {
        System.out.println("Type 'help' for the commands.");
        boolean playing = true;
        while (playing && input.hasNextLine()) {
            playing = handle(input.nextLine());
        }
    }

    // Handles one typed line. Returns false when the user quits.
    public boolean handle(String line) {
        try {
            Command command = parser.parse(line);
            return execute(command);
        } catch (InvalidCommandException e) {
            // CHECKED: parse() declares it, so the compiler insists it is handled here
            System.out.println("  ! " + e.getMessage());
        } catch (MatchStateException e) {
            // UNCHECKED: nothing forces this catch, but without it the app would stop mid-match
            System.out.println("  ! " + e.getMessage());
        }
        return true;
    }

    private boolean execute(Command command) {
        // FEATURE: switch expression + pattern matching (record patterns, 'var', a 'when' guard).
        // Command is a sealed interface, so no 'default' is needed.
        String output = switch (command) {
            case RecordStat(StatType type, Side side, MatchTime time) ->
                    tracker.record(type, side, time).timelineLine();
            case RecordGoal(Side side, MatchTime time, String scorer) when scorer.isBlank() ->
                    tracker.recordGoal(side, time).timelineLine() + scoreLine();
            case RecordGoal(var side, var time, var scorer) ->
                    tracker.recordGoal(side, time, scorer).timelineLine() + scoreLine();
            case RecordCard card ->
                    tracker.recordCard(card.colour(), card.side(), card.shirtNumber(), card.time(), card.reason())
                            .timelineLine();
            case Whistle(Phase next) -> whistle(next) + scoreLine();
            case Undo undo -> tracker.undo() + scoreLine();
            case Show(View view) -> show(view);
            case Quit quit -> "Final score" + scoreLine() + "\n" + StatsPrinter.table(tracker.snapshot());
        };
        System.out.println(output);
        // FEATURE: pattern matching for instanceof
        return !(command instanceof Quit);
    }

    // FEATURE: switch expression on an enum
    private String whistle(Phase next) {
        return switch (next) {
            case HALF_TIME -> tracker.halfTime();
            case SECOND_HALF -> tracker.startSecondHalf();
            case FULL_TIME -> tracker.fullTime();
            case FIRST_HALF -> throw new MatchStateException("The first half starts at kick-off");
        };
    }

    // FEATURE: switch expression on an enum, with 'yield' from a block
    private String show(View view) {
        return switch (view) {
            case STATS -> StatsPrinter.table(tracker.snapshot());
            case TIMELINE -> StatsPrinter.timeline(tracker.events(event -> true));
            case CARDS -> {
                var cards = tracker.events(event -> event instanceof CardEvent);
                yield cards.isEmpty() ? "No cards shown" : StatsPrinter.timeline(cards);
            }
            case HELP -> Java27Features.helpText();
        };
    }

    private String scoreLine() {
        return "   [" + tracker.team(Side.HOME).getCode() + " " + tracker.getScore().text() + " "
                + tracker.team(Side.AWAY).getCode() + "]";
    }
}
