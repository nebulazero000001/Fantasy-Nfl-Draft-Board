package fantasydraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console interface for the Fantasy NFL Draft Board. All draft logic lives in {@link DraftBoard};
 * this class only reads input and prints screens.
 */
public class Main {

    private static final int BOARD_PAGE_SIZE = 15;

    private final Scanner in;
    private DraftBoard draft;

    /**
     * Creates the interface.
     *
     * @param in the scanner to read user input from
     */
    public Main(Scanner in) {
        this.in = in;
    }

    /**
     * Program entry point.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        new Main(new Scanner(System.in)).run();
    }

    /** Sets up the draft and then loops on the main menu until the user quits. */
    public void run() {
        System.out.println("=== Fantasy NFL Draft Board ===");
        setup();
        boolean running = true;
        while (running) {
            printStatus();
            System.out.println("1) View draft board");
            System.out.println("2) Make a pick");
            System.out.println("3) Auto-pick best available");
            System.out.println("4) View a team roster");
            System.out.println("5) Propose a trade");
            System.out.println("6) Review trade offers");
            System.out.println("7) Standings");
            System.out.println("0) Quit");
            String choice = ask("Choose an option: ");
            switch (choice) {
                case "1": viewBoard(); break;
                case "2": makePick(); break;
                case "3": autoPick(); break;
                case "4": viewRoster(); break;
                case "5": proposeTrade(); break;
                case "6": reviewOffers(); break;
                case "7": showStandings(); break;
                case "0": running = false; break;
                default: System.out.println("Please enter a number from 0 to 7.");
            }
        }
        System.out.println("Thanks for drafting!");
    }

    // ------------------------------------------------------------------ setup

    private void setup() {
        while (draft == null) {
            int teamCount = askInt("How many teams (2-8)? ", 2, 8);
            List<String> names = new ArrayList<>();
            for (int i = 1; i <= teamCount; i++) {
                String name = ask("Name for team " + i + " (blank for Team " + i + "): ");
                names.add(name.isEmpty() ? "Team " + i : name);
            }
            int rounds = askInt("How many rounds (1-6)? ", 1, 6);
            try {
                draft = new DraftBoard(names, rounds);
            } catch (IllegalArgumentException e) {
                System.out.println("Could not start the draft: " + e.getMessage());
            }
        }
        System.out.println("Draft created: " + draft.getTeams().size() + " teams, "
                + draft.getTotalRounds() + " rounds, " + draft.availableCount() + " athletes on the board.");
    }

    private void printStatus() {
        System.out.println();
        if (draft.isDraftOver()) {
            System.out.println("--- Draft complete! Check the standings (option 7). ---");
        } else {
            System.out.println("--- Round " + draft.getRound() + " of " + draft.getTotalRounds()
                    + " | Pick #" + draft.getNextPickNumber()
                    + " | On the clock: " + draft.currentTeam().getTeamName() + " ---");
        }
        if (draft.pendingOfferCount() > 0) {
            System.out.println("(" + draft.pendingOfferCount() + " trade offer(s) waiting - option 6)");
        }
    }

    // ------------------------------------------------------------- menu items

    private void viewBoard() {
        String pos = ask("Position filter (QB, RB, WR, TE, K) or blank for all: ");
        List<Athlete> board = pos.isEmpty() ? draft.rankedBoard() : draft.rankedBoard(pos);
        if (board.isEmpty()) {
            System.out.println("No available athletes match.");
            return;
        }
        int shown = Math.min(BOARD_PAGE_SIZE, board.size());
        for (int i = 0; i < shown; i++) {
            System.out.printf("%2d. %s%n", i + 1, board.get(i).describe());
        }
        if (board.size() > shown) {
            System.out.println("... and " + (board.size() - shown) + " more. Filter by position to see others.");
        }
    }

    private void makePick() {
        if (draft.isDraftOver()) {
            System.out.println("The draft is over.");
            return;
        }
        String input = ask(draft.currentTeam().getTeamName()
                + ", enter an athlete name (or a board number from the full board): ");
        Athlete chosen = null;
        if (input.matches("\\d+")) {
            int rank = Integer.parseInt(input);
            List<Athlete> board = draft.rankedBoard();
            if (rank >= 1 && rank <= board.size()) {
                chosen = board.get(rank - 1);
            }
        } else {
            chosen = draft.findAvailable(input);
        }
        if (chosen == null) {
            System.out.println("No single available athlete matches \"" + input + "\". Try the full name.");
            return;
        }
        DraftTeam team = draft.makePick(chosen);
        System.out.println(team.getTeamName() + " drafted " + chosen.describe());
    }

    private void autoPick() {
        if (draft.isDraftOver()) {
            System.out.println("The draft is over.");
            return;
        }
        DraftTeam team = draft.currentTeam();
        Athlete picked = draft.autoPick();
        System.out.println(team.getTeamName() + " auto-drafted " + picked.describe());
    }

    private void viewRoster() {
        DraftTeam team = askTeam("Team name: ");
        if (team == null) {
            return;
        }
        System.out.println(team);
        if (team.rosterSize() == 0) {
            System.out.println("  (no players yet)");
        }
        for (Athlete a : team.getRoster()) {
            System.out.println("  " + a.describe());
        }
    }

    private void proposeTrade() {
        DraftTeam from = askTeam("Team making the offer: ");
        if (from == null) {
            return;
        }
        DraftTeam to = askTeam("Team being asked: ");
        if (to == null) {
            return;
        }
        String giving = ask("Player " + from.getTeamName() + " gives up: ");
        String receiving = ask("Player " + from.getTeamName() + " wants from " + to.getTeamName() + ": ");
        try {
            TradeOffer offer = draft.proposeTrade(from.getTeamName(), to.getTeamName(), giving, receiving);
            System.out.println("Offer added: " + offer.describe());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create the offer: " + e.getMessage());
        }
    }

    private void reviewOffers() {
        if (draft.pendingOfferCount() == 0) {
            System.out.println("No trade offers are waiting.");
            return;
        }
        TradeOffer top = draft.peekOffer();
        System.out.println("Newest offer (" + draft.pendingOfferCount() + " waiting): " + top.describe());
        String answer = ask("Accept (a), reject (r), or leave it (blank)? ").toLowerCase();
        if (answer.equals("a")) {
            if (draft.acceptTopOffer()) {
                System.out.println("Trade accepted. The players have switched teams.");
            } else {
                System.out.println("That offer is no longer valid (a roster changed), so it was removed.");
            }
        } else if (answer.equals("r")) {
            draft.rejectTopOffer();
            System.out.println("Offer rejected.");
        } else {
            System.out.println("Offer left on the stack.");
        }
    }

    private void showStandings() {
        System.out.println("Standings (total projected points):");
        int place = 1;
        for (DraftTeam t : draft.standings()) {
            System.out.printf("%d. %s%n", place++, t);
        }
        if (draft.isDraftOver()) {
            System.out.println("Winner: " + draft.standings().get(0).getTeamName() + "!");
        }
    }

    // ---------------------------------------------------------------- helpers

    private DraftTeam askTeam(String prompt) {
        String name = ask(prompt);
        DraftTeam team = draft.getTeam(name);
        if (team == null) {
            System.out.println("There is no team named \"" + name + "\".");
        }
        return team;
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            System.out.println("(end of input)");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private int askInt(String prompt, int min, int max) {
        while (true) {
            String text = ask(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }
}
