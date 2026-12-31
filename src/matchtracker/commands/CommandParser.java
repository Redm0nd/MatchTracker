package matchtracker.commands;

import java.util.Arrays;
import java.util.function.Supplier;

import matchtracker.commands.Command.Quit;
import matchtracker.commands.Command.RecordCard;
import matchtracker.commands.Command.RecordGoal;
import matchtracker.commands.Command.RecordStat;
import matchtracker.commands.Command.Show;
import matchtracker.commands.Command.Undo;
import matchtracker.commands.Command.View;
import matchtracker.commands.Command.Whistle;
import matchtracker.exceptions.InvalidCommandException;
import matchtracker.model.CardColour;
import matchtracker.model.Half;
import matchtracker.model.MatchTime;
import matchtracker.model.Phase;
import matchtracker.model.Side;
import matchtracker.model.StatType;

// Turns a line typed during the game into a Command.
//   fk home                 free kick to the home team, time taken from the clock
//   throw away @27          throw-in to the away team in the 27th minute
//   goal home Farrell @45+2 goal in the 2nd minute of first-half additional time
//   yellow away 8 dissent @38
//   ht | 2h | ft            half time, second half kicks off, full time
//   stats | timeline | cards | undo | help | quit
public class CommandParser {

    // Supplies the match time from the clock when the user does not type one (@minute)
    private final Supplier<MatchTime> clock;
    // Supplies the half being played, to decide what a typed minute over 45 means
    private final Supplier<Half> currentHalf;

    public CommandParser(Supplier<MatchTime> clock, Supplier<Half> currentHalf) {
        this.clock = clock;
        this.currentHalf = currentHalf;
    }

    // 'throws InvalidCommandException' is required because it is a checked exception
    public Command parse(String line) throws InvalidCommandException {
        if (line == null || line.isBlank()) {
            throw new InvalidCommandException("Nothing typed. Type 'help' for the commands");
        }
        // FEATURE: String methods - strip, split, toLowerCase
        String[] words = line.strip().split("\\s+");
        String keyword = words[0].toLowerCase();

        // FEATURE: switch expression
        return switch (keyword) {
            case "stats" -> new Show(View.STATS);
            case "timeline" -> new Show(View.TIMELINE);
            case "cards" -> new Show(View.CARDS);
            case "help" -> new Show(View.HELP);
            case "ht" -> new Whistle(Phase.HALF_TIME);
            case "2h" -> new Whistle(Phase.SECOND_HALF);
            case "ft" -> new Whistle(Phase.FULL_TIME);
            case "undo" -> new Undo();
            case "quit", "exit" -> new Quit();
            default -> parseEvent(keyword, words);
        };
    }

    private Command parseEvent(String keyword, String[] words) throws InvalidCommandException {
        boolean isCard = keyword.equals("yellow") || keyword.equals("red");
        StatType type = StatType.fromCode(keyword);
        if (!keyword.equals("goal") && !isCard && type == null) {
            throw new InvalidCommandException("Unknown command '" + keyword + "'. Type 'help' for the commands");
        }
        if (words.length < 2) {
            throw new InvalidCommandException("'" + keyword + "' needs a team: home or away");
        }
        Side side = Side.fromText(words[1]);
        if (side == null) {
            throw new InvalidCommandException("'" + words[1] + "' is not a team. Use home or away");
        }

        // An optional @minute at the end overrides the clock
        int end = words.length;
        MatchTime time;
        String last = words[end - 1];
        if (last.startsWith("@")) {
            time = toMatchTime(last.substring(1));
            end--;
        } else {
            time = clock.get();
        }
        // FEATURE: arrays - the words between the team and the @minute
        String[] details = Arrays.copyOfRange(words, 2, end);

        if (keyword.equals("goal")) {
            return new RecordGoal(side, time, String.join(" ", details));
        }
        if (isCard) {
            if (details.length == 0) {
                throw new InvalidCommandException("'" + keyword + "' needs a shirt number, e.g. " + keyword + " home 8");
            }
            int shirtNumber = toNumber(details[0], "shirt number");
            String reason = String.join(" ", Arrays.copyOfRange(details, 1, details.length));
            CardColour colour = keyword.equals("yellow") ? CardColour.YELLOW : CardColour.RED;
            return new RecordCard(colour, side, shirtNumber, time, reason);
        }
        if (details.length > 0) {
            throw new InvalidCommandException("Did not understand '" + String.join(" ", details)
                    + "'. Use @ for the minute, e.g. " + keyword + " home @27");
        }
        return new RecordStat(type, side, time);
    }

    // Understands "27", "45+2" and "90+3".
    //   45+2 / 90+3  -> additional time in the first / second half
    //   1 to 45      -> always the first half
    //   46 and up    -> belongs to the half being played: 47 typed during the first half is 45+2',
    //                   47 typed during the second half is 47'
    private MatchTime toMatchTime(String text) throws InvalidCommandException {
        int plus = text.indexOf('+');
        if (plus >= 0) {
            int base = toNumber(text.substring(0, plus), "minute");
            int added = toNumber(text.substring(plus + 1), "amount of additional time");
            if (base != Half.FIRST.lastMinute() && base != Half.SECOND.lastMinute()) {
                throw new InvalidCommandException("Additional time is written 45+2 or 90+3, not " + text);
            }
            if (added < 1) {
                throw new InvalidCommandException("Additional time must be at least 1 minute, not " + added);
            }
            Half half = base == Half.FIRST.lastMinute() ? Half.FIRST : Half.SECOND;
            return new MatchTime(half, base + added);
        }
        int minute = toNumber(text, "minute");
        Half half = minute <= Half.FIRST.lastMinute() ? Half.FIRST : currentHalf.get();
        return new MatchTime(half, minute);
    }

    private int toNumber(String text, String what) throws InvalidCommandException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            // An unchecked exception from the Java API is caught and re-thrown as our checked one
            throw new InvalidCommandException("'" + text + "' is not a valid " + what, e);
        }
    }
}
