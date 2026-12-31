package matchtracker.commands;

import matchtracker.model.CardColour;
import matchtracker.model.MatchTime;
import matchtracker.model.Phase;
import matchtracker.model.Side;
import matchtracker.model.StatType;

// FEATURE: sealed interface - only the records below may implement it.
// That lets a switch over a Command be checked by the compiler as covering every case.
// FEATURE: records - each command is a small immutable carrier of what the user typed
public sealed interface Command
        permits Command.RecordStat, Command.RecordGoal, Command.RecordCard, Command.Whistle,
                Command.Undo, Command.Show, Command.Quit {

    record RecordStat(StatType type, Side side, MatchTime time) implements Command { }

    record RecordGoal(Side side, MatchTime time, String scorer) implements Command { }

    record RecordCard(CardColour colour, Side side, int shirtNumber, MatchTime time, String reason) implements Command { }

    // The referee's whistle: ht (half time), 2h (second half kicks off), ft (full time)
    record Whistle(Phase next) implements Command { }

    record Undo() implements Command { }

    record Show(View view) implements Command { }

    record Quit() implements Command { }

    enum View { STATS, TIMELINE, CARDS, HELP }
}
