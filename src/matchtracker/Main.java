package matchtracker;

import java.util.Scanner;

import matchtracker.model.Team;
import matchtracker.service.MatchConsole;
import matchtracker.service.MatchTracker;

// MatchTracker - keeps the score, stats and timeline of a football match as it is played.
//   java --enable-preview -cp out matchtracker.Main         live mode: type commands during a game
//   java --enable-preview -cp out matchtracker.Main demo    runs every user story with sample data
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            Demo.run();
            return;
        }

        // try-with-resources closes the Scanner when the block ends
        try (var input = new Scanner(System.in)) {
            System.out.print("Home team: ");
            var home = new Team(input.nextLine());
            System.out.print("Away team: ");
            var away = new Team(input.nextLine());

            // The clock starts now, so events without an @minute are stamped from this moment
            var tracker = new MatchTracker(home, away);
            System.out.println("Kick-off! " + home + " v " + away);
            System.out.println("Type ht at the half-time whistle and ft at full time.");
            new MatchConsole(tracker).run(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not start the match: " + e.getMessage());
        }
    }
}
