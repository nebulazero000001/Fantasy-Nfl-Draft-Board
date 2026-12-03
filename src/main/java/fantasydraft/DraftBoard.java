package fantasydraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Stack;

/**
 * The draft engine. It holds all of the program's data structures and contains no console code,
 * so it can be tested on its own.
 *
 * <ul>
 *   <li>{@code List<Athlete> available}: the athletes still on the board, in the order they were loaded.</li>
 *   <li>{@code Map<String, DraftTeam> teams}: looks up a team by its (lower-case) name.</li>
 *   <li>{@code Queue<DraftTeam> pickOrder}: a {@link LinkedList} of the teams still to pick in the current round.</li>
 *   <li>{@code Stack<TradeOffer> pendingOffers}: trade offers, newest on top (last in, first out).</li>
 * </ul>
 *
 * <p>The draft is a "snake" draft: round 1 goes in the order the teams were entered, round 2 goes in
 * the reverse order, round 3 goes forward again, and so on.</p>
 */
public class DraftBoard {

    private final List<Athlete> available = new ArrayList<>();
    private final Map<String, DraftTeam> teams = new LinkedHashMap<>();
    private final List<DraftTeam> draftOrder = new ArrayList<>();
    private final Queue<DraftTeam> pickOrder = new LinkedList<>();
    private final Stack<TradeOffer> pendingOffers = new Stack<>();
    private final int totalRounds;
    private int round = 1;
    private int picksMade = 0;

    /**
     * Creates a draft with the sample athletes loaded and the first round ready to start.
     *
     * @param teamNames   the team names in round-one pick order (at least 2, no duplicates)
     * @param totalRounds how many rounds each team drafts (at least 1)
     * @throws IllegalArgumentException if the settings are invalid or there are not enough athletes
     */
    public DraftBoard(List<String> teamNames, int totalRounds) {
        if (teamNames.size() < 2) {
            throw new IllegalArgumentException("A draft needs at least 2 teams.");
        }
        if (totalRounds < 1) {
            throw new IllegalArgumentException("A draft needs at least 1 round.");
        }
        for (String name : teamNames) {
            String key = name.trim().toLowerCase();
            if (key.isEmpty() || teams.containsKey(key)) {
                throw new IllegalArgumentException("Team names must be unique and not blank.");
            }
            DraftTeam team = new DraftTeam(name.trim());
            teams.put(key, team);
            draftOrder.add(team);
        }
        this.totalRounds = totalRounds;
        loadSampleAthletes();
        if (teamNames.size() * totalRounds > available.size()) {
            throw new IllegalArgumentException("Not enough athletes (" + available.size()
                    + ") for " + teamNames.size() + " teams x " + totalRounds + " rounds.");
        }
        refillQueue();
    }

    /**
     * Loads the sample athletes. The points are made-up projections for this project, not real
     * forecasts, and they are listed in no particular order on purpose so the sort has work to do.
     */
    private void loadSampleAthletes() {
        Object[][] data = {
            {"Josh Allen", "QB", 372.0}, {"Saquon Barkley", "RB", 318.5}, {"Ja'Marr Chase", "WR", 336.0},
            {"Brock Bowers", "TE", 214.0}, {"Harrison Butker", "K", 141.0}, {"Lamar Jackson", "QB", 365.5},
            {"Bijan Robinson", "RB", 322.0}, {"Justin Jefferson", "WR", 329.5}, {"Trey McBride", "TE", 205.5},
            {"Brandon Aubrey", "K", 148.0}, {"Patrick Mahomes", "QB", 351.0}, {"Derrick Henry", "RB", 289.0},
            {"CeeDee Lamb", "WR", 318.0}, {"George Kittle", "TE", 186.0}, {"Jake Elliott", "K", 133.5},
            {"Jalen Hurts", "QB", 358.0}, {"Jahmyr Gibbs", "RB", 311.0}, {"Amon-Ra St. Brown", "WR", 307.5},
            {"Travis Kelce", "TE", 172.0}, {"Tyler Bass", "K", 127.0}, {"Joe Burrow", "QB", 344.0},
            {"Christian McCaffrey", "RB", 303.5}, {"Puka Nacua", "WR", 301.0}, {"Sam LaPorta", "TE", 158.5},
            {"Jayden Daniels", "QB", 349.5}, {"Josh Jacobs", "RB", 262.0}, {"Malik Nabers", "WR", 294.0},
            {"Mark Andrews", "TE", 163.0}, {"Dak Prescott", "QB", 322.0}, {"Jonathan Taylor", "RB", 281.5},
            {"Tyreek Hill", "WR", 276.0}, {"T.J. Hockenson", "TE", 149.0}, {"Justin Herbert", "QB", 318.5},
            {"Kyren Williams", "RB", 254.0}, {"A.J. Brown", "WR", 283.5}, {"David Njoku", "TE", 144.5},
            {"Brock Purdy", "QB", 331.0}, {"De'Von Achane", "RB", 268.5}, {"Brian Thomas Jr.", "WR", 262.5},
            {"Baker Mayfield", "QB", 309.0}, {"Breece Hall", "RB", 247.0}, {"Nico Collins", "WR", 271.0},
            {"James Cook", "RB", 238.5}, {"Garrett Wilson", "WR", 249.0}, {"Drake London", "WR", 255.5},
            {"Alvin Kamara", "RB", 231.0}, {"Davante Adams", "WR", 239.0}, {"Terry McLaurin", "WR", 226.0}
        };
        for (Object[] row : data) {
            available.add(new Athlete((String) row[0], (String) row[1], (Double) row[2]));
        }
    }

    /** Puts the teams for the current round into the pick queue (reversed on even rounds). */
    private void refillQueue() {
        List<DraftTeam> order = new ArrayList<>(draftOrder);
        if (round % 2 == 0) {
            Collections.reverse(order);
        }
        pickOrder.addAll(order);
    }

    // ------------------------------------------------------------------ board

    /**
     * Returns the athletes still available, ranked best first using the custom insertion sort.
     *
     * @return a new list; changing it does not change the board
     */
    public List<Athlete> rankedBoard() {
        List<Athlete> copy = new ArrayList<>(available);
        SortUtil.insertionSort(copy);
        return copy;
    }

    /**
     * Returns the ranked board filtered to one position.
     *
     * @param position the position abbreviation, such as WR (case does not matter)
     * @return the matching available athletes, best first
     */
    public List<Athlete> rankedBoard(String position) {
        List<Athlete> result = new ArrayList<>();
        for (Athlete a : rankedBoard()) {
            if (a.getPosition().equalsIgnoreCase(position)) {
                result.add(a);
            }
        }
        return result;
    }

    /**
     * Finds an available athlete by name. An exact match (ignoring case) wins; otherwise a partial
     * match is accepted only if exactly one available athlete contains the text.
     *
     * @param query the full or partial name
     * @return the athlete, or {@code null} if there is no match or the match is ambiguous
     */
    public Athlete findAvailable(String query) {
        String q = query.trim().toLowerCase();
        if (q.isEmpty()) {
            return null;
        }
        Athlete partial = null;
        int partialCount = 0;
        for (Athlete a : available) {
            String n = a.getName().toLowerCase();
            if (n.equals(q)) {
                return a;
            }
            if (n.contains(q)) {
                partial = a;
                partialCount++;
            }
        }
        return partialCount == 1 ? partial : null;
    }

    // ------------------------------------------------------------------ draft

    /** @return the number of athletes still on the board */
    public int availableCount() {
        return available.size();
    }

    /** @return {@code true} once every team has made all of its picks */
    public boolean isDraftOver() {
        return picksMade == draftOrder.size() * totalRounds;
    }

    /** @return the team whose turn it is, or {@code null} if the draft is over */
    public DraftTeam currentTeam() {
        return pickOrder.peek();
    }

    /** @return the current round number, starting at 1 */
    public int getRound() {
        return round;
    }

    /** @return how many rounds the draft has */
    public int getTotalRounds() {
        return totalRounds;
    }

    /** @return the number of the next pick overall, starting at 1 */
    public int getNextPickNumber() {
        return picksMade + 1;
    }

    /**
     * Lets the team on the clock draft an athlete.
     *
     * @param athlete the athlete to draft; must still be available
     * @return the team that made the pick
     * @throws IllegalStateException    if the draft is over
     * @throws IllegalArgumentException if the athlete is not available
     */
    public DraftTeam makePick(Athlete athlete) {
        if (isDraftOver()) {
            throw new IllegalStateException("The draft is over.");
        }
        if (!available.contains(athlete)) {
            throw new IllegalArgumentException("That athlete is not available.");
        }
        DraftTeam team = pickOrder.poll();
        team.addPick(athlete);
        available.remove(athlete);
        picksMade++;
        if (pickOrder.isEmpty() && !isDraftOver()) {
            round++;
            refillQueue();
        }
        return team;
    }

    /**
     * Drafts the best available athlete for the team on the clock.
     *
     * @return the athlete that was picked
     * @throws IllegalStateException if the draft is over
     */
    public Athlete autoPick() {
        if (isDraftOver()) {
            throw new IllegalStateException("The draft is over.");
        }
        Athlete best = rankedBoard().get(0);
        makePick(best);
        return best;
    }

    // ------------------------------------------------------------------ teams

    /** @return the teams in round-one pick order */
    public List<DraftTeam> getTeams() {
        return new ArrayList<>(draftOrder);
    }

    /**
     * Looks up a team by name using the map.
     *
     * @param name the team name (case does not matter)
     * @return the team, or {@code null} if there is no such team
     */
    public DraftTeam getTeam(String name) {
        return teams.get(name.trim().toLowerCase());
    }

    /**
     * Ranks the teams by total projected points, best first, using the custom insertion sort.
     *
     * @return a new list of teams
     */
    public List<DraftTeam> standings() {
        List<DraftTeam> ranked = new ArrayList<>(draftOrder);
        SortUtil.insertionSort(ranked);
        return ranked;
    }

    // ----------------------------------------------------------------- trades

    /**
     * Creates a trade offer and pushes it on top of the offer stack.
     *
     * @param fromName      the team making the offer
     * @param toName        the team being asked
     * @param givingName    the athlete {@code fromName} gives up (must be on that roster)
     * @param receivingName the athlete {@code fromName} wants (must be on {@code toName}'s roster)
     * @return the new offer
     * @throws IllegalArgumentException if a team or athlete cannot be found, or the teams are the same
     */
    public TradeOffer proposeTrade(String fromName, String toName, String givingName, String receivingName) {
        DraftTeam from = getTeam(fromName);
        DraftTeam to = getTeam(toName);
        if (from == null || to == null) {
            throw new IllegalArgumentException("Unknown team name.");
        }
        if (from == to) {
            throw new IllegalArgumentException("A team cannot trade with itself.");
        }
        Athlete giving = findOnRoster(from, givingName);
        Athlete receiving = findOnRoster(to, receivingName);
        if (giving == null) {
            throw new IllegalArgumentException(from.getTeamName() + " does not have \"" + givingName + "\".");
        }
        if (receiving == null) {
            throw new IllegalArgumentException(to.getTeamName() + " does not have \"" + receivingName + "\".");
        }
        TradeOffer offer = new TradeOffer(from, to, giving, receiving);
        pendingOffers.push(offer);
        return offer;
    }

    private Athlete findOnRoster(DraftTeam team, String query) {
        String q = query.trim().toLowerCase();
        if (q.isEmpty()) {
            return null;
        }
        Athlete partial = null;
        int partialCount = 0;
        for (Athlete a : team.getRoster()) {
            String n = a.getName().toLowerCase();
            if (n.equals(q)) {
                return a;
            }
            if (n.contains(q)) {
                partial = a;
                partialCount++;
            }
        }
        return partialCount == 1 ? partial : null;
    }

    /** @return the number of offers waiting for review */
    public int pendingOfferCount() {
        return pendingOffers.size();
    }

    /** @return the newest offer without removing it, or {@code null} if there are none */
    public TradeOffer peekOffer() {
        return pendingOffers.isEmpty() ? null : pendingOffers.peek();
    }

    /**
     * Removes the newest offer and tries to carry it out.
     *
     * @return {@code true} if the trade happened, {@code false} if the offer was no longer valid
     * @throws IllegalStateException if there are no offers
     */
    public boolean acceptTopOffer() {
        if (pendingOffers.isEmpty()) {
            throw new IllegalStateException("There are no pending offers.");
        }
        return pendingOffers.pop().execute();
    }

    /**
     * Removes the newest offer without carrying it out.
     *
     * @return the rejected offer
     * @throws IllegalStateException if there are no offers
     */
    public TradeOffer rejectTopOffer() {
        if (pendingOffers.isEmpty()) {
            throw new IllegalStateException("There are no pending offers.");
        }
        return pendingOffers.pop();
    }
}
