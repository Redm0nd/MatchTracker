#!/bin/bash
# Walks through every user story on a loop: opens the code for the story in the VS Code editor
# and shows that story's output from the demo in this terminal. Ctrl+C stops it.
#   scripts/walkthrough.sh        15 seconds per scene
#   scripts/walkthrough.sh 8      8 seconds per scene
cd "$(dirname "$0")/.."
delay="${1:-15}"

scripts/save-output.sh > /dev/null 2>&1 || { echo "The demo did not run. Try ./run.sh demo to see why."; exit 1; }

code_cli="$(command -v code)"
if [ -z "$code_cli" ]; then
    for candidate in /Applications/Visual\ Studio\ Code*.app/Contents/Resources/app/bin/code; do
        [ -x "$candidate" ] && code_cli="$candidate" && break
    done
fi

# story | source file | text to find in the file | text the output slice starts at ("" = start of story)
scenes=(
"SETUP|run.sh|javac --release 27|"
"US1|src/matchtracker/model/Team.java|public Team(String name) {|"
"US1|src/matchtracker/model/StatType.java|public enum StatType|"
"US2|src/matchtracker/commands/Command.java|public sealed interface Command|"
"US2|src/matchtracker/service/MatchConsole.java|String output = switch (command)|With @minute the time is typed"
"US3|src/matchtracker/service/MatchTracker.java|public GoalEvent recordGoal(Side side, MatchTime time) {|"
"US3|src/matchtracker/model/Score.java|public record Score|"
"US4|src/matchtracker/model/MatchTime.java|public record MatchTime|"
"US4|src/matchtracker/service/MatchTracker.java|public MatchTime currentTime()|During the break"
"US5|src/matchtracker/model/GoalEvent.java|public final class GoalEvent|"
"US5|src/matchtracker/model/MatchEvent.java|public abstract sealed class MatchEvent|> yellow away 8 late tackle"
"US6|src/matchtracker/exceptions/InvalidCommandException.java|public class InvalidCommandException|"
"US6|src/matchtracker/exceptions/MatchStateException.java|public class MatchStateException|UNCHECKED"
"US7|src/matchtracker/service/MatchTracker.java|switch (last) {|"
"US8|src/matchtracker/report/StatsPrinter.java|public static String table|"
"US8|src/matchtracker/service/MatchTracker.java|public int total(Side side, StatType... types)|Goals"
"US9|src/matchtracker/model/MatchSummary.java|public final class MatchSummary|"
"US9|src/matchtracker/Demo.java|Java is ALWAYS call-by-value|Snapshot:"
"US10|src/matchtracker/model/Describable.java|public interface Describable|"
"US10|src/matchtracker/model/CardEvent.java|public String detail()|GOAL        Kildare Town"
"US11|src/matchtracker/Demo.java|Predicate<MatchEvent> isCard|"
"US11|src/matchtracker/Demo.java|METHOD REFERENCES|Anything in additional time"
"US12|src/matchtracker/java27/Java27Features.java|public static String stoppageNote|"
"US12|src/matchtracker/java27/Java27Features.java|private static final LazyConstant|switch on a boolean"
)

total=${#scenes[@]}
while true; do
    number=0
    for scene in "${scenes[@]}"; do
        number=$((number + 1))
        IFS='|' read -r story file find from <<< "$scene"
        line=$(grep -n -m1 -F -- "$find" "$file" | cut -d: -f1)
        [ -n "$code_cli" ] && "$code_cli" -r -g "$PWD/$file:${line:-1}" > /dev/null 2>&1
        rows=$(( $(tput lines 2>/dev/null || echo 24) - 3 ))
        clear
        printf '\033[1;36m[%d/%d] %s   %s:%s\033[0m\n' "$number" "$total" "$story" "${file#src/matchtracker/}" "${line:-1}"
        if [ "$story" = "SETUP" ]; then
            cat output/java-version.txt
            echo
            echo "$ ./run.sh demo      (javac --release 27 --enable-preview, then java --enable-preview)"
        else
            awk -v story="$story" -v from="$from" -v rows="$rows" '
                /^US[0-9]+ / { showing = ($1 == story); started = (from == "") }
                /^=+$/ { next }
                showing && !started && index($0, from) { started = 1 }
                showing && started && shown < rows { print; shown++ }
            ' output/demo.txt
        fi
        sleep "$delay"
    done
done
