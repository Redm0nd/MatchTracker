# MatchTracker

Project for OOP1 in MSc Software Design with Cloud Native Computing TUS 2026/2027

## What is it?

A console application for tracking a football match as it is played: goals, cards, free kicks,
throw-ins, corners and other stats, with a live stats table, a timeline and undo.
Clubs and players in the demo are made up.

## Why did I pick this?
I love football! I am an assistant referee in the League of Ireland and this was fun to implement all the features in Java 

## How to run

Couple of ways here --> You can run in a traditional java sense or use the `run.sh` script below. 

Obviously needs Java 27 for all the features. 

Needs JDK 27 (`java -version` should show 27).

```
./run.sh          # live mode: type commands during a game
./run.sh demo     # runs every user story with sample data
```

or by hand:

```
javac --release 27 --enable-preview -d out $(find src -name "*.java")
java --enable-preview -cp out matchtracker.Main
java --enable-preview -cp out matchtracker.Main demo
```

`--enable-preview` is needed at compile time and at run time. `Java27Features.java` uses two
Java 27 preview features and javac refuses to compile it without the flag
("primitive patterns are a preview feature and are disabled by default").
In IntelliJ: set the project SDK to 27, set the language level to "27 (Preview)" and add
`--enable-preview` to the run configuration's VM options.

Everything outside `matchtracker/java27` is standard Java 21.

## Commands

Add `@minute` to the end of an event to set the time yourself (`@27`, `@45+2`, `@90+3`).
Without it the time is taken from the match clock.

| Command | Meaning |
|---|---|
| `fk home`, `throw away`, `corner home`, `gk away`, `offside home`, `shot away`, `foul home` | Count a stat for that team |
| `goal home Farrell @12` | Goal (scorer optional) |
| `yellow away 8 dissent` | Yellow card for shirt number 8 (reason optional). A second yellow becomes a red |
| `red home 10` | Straight red card |
| `ht` | Half-time whistle. Stops the clock and starts the 15 minute break |
| `2h` | Second half kicks off now (only needed if the break is not exactly 15 minutes) |
| `ft` | Full-time whistle |
| `stats`, `timeline`, `cards` | Show the stats table, every event in match order, or the cards |
| `undo` | Remove the last event and reverse its effect (also cancels a half-time whistle blown by mistake) |
| `help`, `quit` | |

## How the match clock works

- The first half starts when the match is created. Once it passes 45 minutes the clock shows
  additional time: `45+1'`, `45+2'` and so on, until `ht` is typed.
- `ht` stops the clock. Entries without `@minute` are refused during the break.
- The second half starts at `46'`, either when `2h` is typed or by itself 15 minutes after `ht`.
  Past 90 minutes it shows `90+1'`, `90+2'` and so on, until `ft` is typed.
- A typed minute from 1 to 45 always means the first half. A typed minute over 45 belongs to the
  half being played, so `@47` is `45+2'` before the second half starts and `47'` after it.

## User stories

| # | Story | Features shown |
|---|---|---|
| US1 | Set up a match | classes, this() v this., LVTI, enums, Date API |
| US2 | Record free kicks, throw-ins, corners and other stats | String, arrays, records, sealed interface, switch expressions, pattern matching, encapsulation |
| US3 | Record goals and keep the score | method overloading, this(), records |
| US4 | Handle additional time and the 15 minute half-time break | Date API (Clock, Duration, LocalDateTime), enums, records |
| US5 | Record yellow and red cards | inheritance, super(), List/ArrayList |
| US6 | Cope with typing mistakes and impossible events | checked and unchecked exceptions |
| US7 | Undo the last entry | sealed classes, pattern matching in switch |
| US8 | Show the live stats | StringBuilder, varargs, arrays |
| US9 | Take a snapshot that later events cannot change | custom immutable type, defensive copying, call-by-value |
| US10 | Show the match timeline | interfaces (default, static, private methods), overriding, polymorphism, super. |
| US11 | Filter the timeline | lambdas (Predicate), final / effectively final, method references |
| US12 | Java 27 | JEP 532 primitive types in patterns, instanceof and switch; JEP 531 lazy constants |

## How to find each feature

Search the source for `FEATURE:` to jump to each one.

| Feature | File |
|---|---|
| this() v this., encapsulation, arrays | `model/Team.java` |
| super(), super., overriding | `model/GoalEvent.java`, `model/CardEvent.java` |
| Sealed class, inheritance | `model/MatchEvent.java` |
| Interface with private, default and static methods | `model/Describable.java` |
| Enums | `model/StatType.java`, `model/Side.java`, `model/Half.java`, `model/Phase.java` |
| Records | `model/MatchTime.java`, `model/Score.java`, `commands/Command.java` |
| Sealed interface | `commands/Command.java` |
| Custom immutable type, defensive copying | `model/MatchSummary.java` |
| Checked / unchecked exceptions | `exceptions/InvalidCommandException.java`, `exceptions/MatchStateException.java` |
| String methods, arrays | `commands/CommandParser.java` |
| Method overloading, varargs, Predicate, Date API, pattern matching on a sealed class | `service/MatchTracker.java` |
| Switch expressions, pattern matching (record patterns) | `service/MatchConsole.java` |
| StringBuilder | `report/StatsPrinter.java` |
| LVTI, lambdas, effectively final, method references, call-by-value | `Demo.java` |
| A clock the demo can move forward (extends `java.time.Clock`) | `DemoClock.java` |
| Java 27 preview features | `java27/Java27Features.java` |

## UML

Class diagram is in [UML.md](UML.md).
