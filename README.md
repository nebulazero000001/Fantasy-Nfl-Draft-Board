# Fantasy NFL Draft Board

A console program that runs a fantasy football snake draft. You choose the teams, take turns drafting players from a ranked board, trade players between teams, and see which team has the most projected points.

The player list is 48 sample players (QB, RB, WR, TE, K). The projected points are made-up numbers for this class project, not real forecasts.

## What you need

- Java 17 or newer (check with `java -version`)
- Nothing else. Gradle downloads itself through the included wrapper.

## How to run it

From the project folder (the one with `build.gradle`):

**Mac / Linux**
```
./gradlew run --console=plain
```

**Windows**
```
gradlew.bat run --console=plain
```

`--console=plain` keeps Gradle's progress bar from mixing with the menu.

To run the tests:
```
./gradlew test        (Windows: gradlew.bat test)
```

## Starting a draft

When the program starts it asks three things:

1. **How many teams (2-8)?** Type a number.
2. **A name for each team.** Type a name, or press Enter to use "Team 1", "Team 2", and so on.
3. **How many rounds (1-6)?** Each team drafts one player per round. There must be enough players for every pick (for example, 8 teams x 6 rounds is too many and will be refused).

## The draft rules

- It is a **snake draft**. Round 1 goes in the order you entered the teams, round 2 goes in reverse, round 3 goes forward again, and so on.
- The line above the menu always shows the round, the pick number, and which team is on the clock.
- The draft ends when every team has made all of its picks.

## The menu

| Option | What it does |
|---|---|
| **1) View draft board** | Shows the best available players first. Type a position (`QB`, `RB`, `WR`, `TE`, `K`) to filter, or press Enter for everyone. Shows the top 15 of the list. |
| **2) Make a pick** | The team on the clock drafts a player. Type the player's name (a partial name works if only one player matches, for example `mahomes`), or type a number to pick that rank from the full board (so `1` is the best player available). |
| **3) Auto-pick best available** | The team on the clock drafts the highest-ranked player left. |
| **4) View a team roster** | Type a team name to see its players and its total projected points. |
| **5) Propose a trade** | Type the team making the offer, the team being asked, the player the first team gives up, and the player it wants. The offer is added to the pile of pending offers. |
| **6) Review trade offers** | Shows the **newest** offer first. Type `a` to accept (the two players switch teams), `r` to reject, or press Enter to leave it for later. |
| **7) Standings** | Ranks the teams by total projected points. When the draft is over it names the winner. |
| **0) Quit** | Exits the program. |

### Trade notes

- Trades are one player for one player. Each team must own the player it is giving.
- Offers are reviewed newest first. If an older offer is no longer possible (a player already moved in another trade), accepting it removes it and tells you it is no longer valid.
- Trades can be proposed during or after the draft.
- A `(N trade offer(s) waiting)` note appears above the menu while offers are pending.

## Example session

```
How many teams (2-8)? 2
Name for team 1 (blank for Team 1): Alpha
Name for team 2 (blank for Team 2): Bravo
How many rounds (1-6)? 2

--- Round 1 of 2 | Pick #1 | On the clock: Alpha ---
Choose an option: 3
Alpha auto-drafted Josh Allen (QB) - 372.0 pts [Elite]

--- Round 1 of 2 | Pick #2 | On the clock: Bravo ---
Choose an option: 2
Bravo, enter an athlete name (or a board number from the full board): Jackson
Bravo drafted Lamar Jackson (QB) - 365.5 pts [Elite]
```

## How it is built

| Requirement | Where it is used |
|---|---|
| List | `DraftBoard.available` holds the athletes still on the board. Each `DraftTeam` keeps its roster in a list. |
| Map | `DraftBoard.teams` finds a team by name. |
| Queue | `DraftBoard.pickOrder` is a `LinkedList` of the teams still to pick in the current round. |
| Stack | `DraftBoard.pendingOffers` holds trade offers, newest on top. |
| Custom objects | `Athlete`, `DraftTeam`, and `TradeOffer`, each with methods beyond getters and setters. |
| Custom sort | `SortUtil.insertionSort` sorts athletes and teams using `Comparable`. No built-in sort is used. |
| User interface | `Main` is the console menu. |

All draft logic is in `DraftBoard`, and `Main` only reads input and prints.

## Project layout

```
src/main/java/fantasydraft/   Athlete, DraftTeam, TradeOffer, SortUtil, DraftBoard, Main
src/test/java/fantasydraft/   JUnit 5 tests
ai-documentation/             Screenshots of the AI prompts used for this project
```
