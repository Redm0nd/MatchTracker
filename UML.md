# UML

Class diagram for MatchTracker. GitHub renders it below.

```mermaid
classDiagram
    direction LR

    class Describable {
        <<interface>>
        +time() MatchTime
        +label() String
        +detail() String
        +timelineLine() String
        +stamp(MatchTime time)$ String
    }

    class MatchEvent {
        <<abstract sealed>>
        -MatchTime time
        -Side side
        -String teamName
        +time() MatchTime
        +side() Side
        +teamName() String
        +detail() String
    }

    class GoalEvent {
        -String scorer
        +label() String
        +detail() String
    }

    class CardEvent {
        -CardColour colour
        -int shirtNumber
        -boolean secondYellow
        -String reason
        +label() String
        +detail() String
    }

    class StatEvent {
        -StatType type
        +label() String
    }

    class MatchTime {
        <<record>>
        +Half half
        +int minute
        +addedTime() int
        +text() String
        +compareTo(MatchTime other) int
    }

    class Score {
        <<record>>
        +int home
        +int away
        +plusGoal(Side side) Score
        +minusGoal(Side side) Score
        +text() String
    }

    class Team {
        -String name
        -String code
        -int[] counts
        -List~Integer~ cautioned
        -List~Integer~ sentOff
        +add(StatType type)
        +remove(StatType type)
        +count(StatType type) int
        +getCounts() int[]
        +caution(int shirtNumber)
        +sendOff(int shirtNumber)
    }

    class MatchSummary {
        <<immutable>>
        -String homeName
        -String awayName
        -Score score
        -int[] homeCounts
        -int[] awayCounts
        -List~MatchEvent~ events
        +count(Side side, StatType type) int
        +getHomeCounts() int[]
        +getEvents() List~MatchEvent~
    }

    class MatchTracker {
        -Team home
        -Team away
        -Clock clock
        -List~MatchEvent~ timeline
        -Score score
        -Phase phase
        +record(StatType type, Side side, MatchTime time) StatEvent
        +recordGoal(Side side, MatchTime time) GoalEvent
        +recordGoal(Side side, MatchTime time, String scorer) GoalEvent
        +recordCard(CardColour colour, Side side, int shirtNumber, MatchTime time, String reason) CardEvent
        +undo() String
        +total(Side side, StatType... types) int
        +events(Predicate~MatchEvent~ filter) List~MatchEvent~
        +snapshot() MatchSummary
        +currentTime() MatchTime
        +halfTime() String
        +startSecondHalf() String
        +fullTime() String
    }

    class MatchConsole {
        -MatchTracker tracker
        -CommandParser parser
        +run(Scanner input)
        +handle(String line) boolean
    }

    class CommandParser {
        +parse(String line) Command
    }

    class Command {
        <<sealed interface>>
    }
    class RecordStat {
        <<record>>
    }
    class RecordGoal {
        <<record>>
    }
    class RecordCard {
        <<record>>
    }
    class Whistle {
        <<record>>
    }
    class Undo {
        <<record>>
    }
    class Show {
        <<record>>
    }
    class Quit {
        <<record>>
    }

    class StatsPrinter {
        <<utility>>
        +table(MatchSummary summary)$ String
        +timeline(List~MatchEvent~ events)$ String
    }

    class Java27Features {
        <<utility>>
        +stoppageNote(int addedMinutes)$ String
        +shareText(int part, int total)$ String
        +redCardType(boolean secondYellow)$ String
        +helpText()$ String
    }

    class InvalidCommandException {
        <<checked>>
    }
    class MatchStateException {
        <<unchecked>>
    }

    class Side {
        <<enumeration>>
        HOME
        AWAY
    }
    class StatType {
        <<enumeration>>
        FREE_KICK
        THROW_IN
        CORNER
        GOAL_KICK
        OFFSIDE
        SHOT
        FOUL
    }
    class CardColour {
        <<enumeration>>
        YELLOW
        RED
    }
    class Half {
        <<enumeration>>
        FIRST
        SECOND
    }
    class Phase {
        <<enumeration>>
        FIRST_HALF
        HALF_TIME
        SECOND_HALF
        FULL_TIME
    }

    class Main
    class Demo
    class DemoClock

    Describable <|.. MatchEvent
    MatchEvent <|-- GoalEvent
    MatchEvent <|-- CardEvent
    MatchEvent <|-- StatEvent
    MatchEvent --> MatchTime
    MatchEvent --> Side
    MatchTime --> Half
    CardEvent --> CardColour
    StatEvent --> StatType

    Command <|.. RecordStat
    Command <|.. RecordGoal
    Command <|.. RecordCard
    Command <|.. Whistle
    Command <|.. Undo
    Command <|.. Show
    Command <|.. Quit

    Exception <|-- InvalidCommandException
    RuntimeException <|-- MatchStateException
    Clock <|-- DemoClock

    MatchTracker o-- "2" Team
    MatchTracker *-- "0..*" MatchEvent
    MatchTracker --> Score
    MatchTracker --> Phase
    MatchTracker ..> MatchSummary : creates
    MatchTracker ..> MatchStateException : throws
    MatchSummary o-- "0..*" MatchEvent
    MatchSummary --> Score

    MatchConsole --> MatchTracker
    MatchConsole --> CommandParser
    MatchConsole ..> StatsPrinter
    MatchConsole ..> Java27Features
    CommandParser ..> Command : creates
    CommandParser ..> InvalidCommandException : throws
    StatsPrinter ..> MatchSummary

    Main --> MatchConsole
    Demo --> MatchConsole
    Demo --> DemoClock
```
