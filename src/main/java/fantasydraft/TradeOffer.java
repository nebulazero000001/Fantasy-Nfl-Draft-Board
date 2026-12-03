package fantasydraft;

/**
 * A proposed one-for-one swap of athletes between two teams.
 *
 * <p>Offers are kept on a stack in {@link DraftBoard}, so the most recent offer is reviewed first.</p>
 */
public class TradeOffer {

    private final DraftTeam fromTeam;
    private final DraftTeam toTeam;
    private final Athlete giving;
    private final Athlete receiving;

    /**
     * Creates an offer.
     *
     * @param fromTeam  the team making the offer
     * @param toTeam    the team being asked
     * @param giving    the athlete {@code fromTeam} gives up
     * @param receiving the athlete {@code fromTeam} wants from {@code toTeam}
     */
    public TradeOffer(DraftTeam fromTeam, DraftTeam toTeam, Athlete giving, Athlete receiving) {
        this.fromTeam = fromTeam;
        this.toTeam = toTeam;
        this.giving = giving;
        this.receiving = receiving;
    }

    /** @return the team making the offer */
    public DraftTeam getFromTeam() {
        return fromTeam;
    }

    /** @return the team being asked */
    public DraftTeam getToTeam() {
        return toTeam;
    }

    /** @return the athlete the offering team gives up */
    public Athlete getGiving() {
        return giving;
    }

    /** @return the athlete the offering team receives */
    public Athlete getReceiving() {
        return receiving;
    }

    /**
     * Checks that the trade can still happen: the two teams are different and each team
     * still owns the athlete it is supposed to give up. Rosters can change after an offer is
     * made (for example after another trade is accepted), so this is checked again at accept time.
     *
     * @return {@code true} if the swap is still possible
     */
    public boolean isValid() {
        return fromTeam != toTeam && fromTeam.owns(giving) && toTeam.owns(receiving);
    }

    /**
     * Carries out the swap if the offer is still valid.
     *
     * @return {@code true} if the athletes were swapped, {@code false} if the offer is no longer valid
     */
    public boolean execute() {
        if (!isValid()) {
            return false;
        }
        fromTeam.removePick(giving);
        toTeam.removePick(receiving);
        fromTeam.addPick(receiving);
        toTeam.addPick(giving);
        return true;
    }

    /**
     * Describes the offer in one line, including the point change for the offering team.
     *
     * @return text such as {@code "Team A offers X to Team B for Y (net +12.0 pts for Team A)"}
     */
    public String describe() {
        double net = receiving.getProjectedPoints() - giving.getProjectedPoints();
        return String.format("%s offers %s to %s for %s (net %+.1f pts for %s)",
                fromTeam.getTeamName(), giving.getName(), toTeam.getTeamName(),
                receiving.getName(), net, fromTeam.getTeamName());
    }

    @Override
    public String toString() {
        return describe();
    }
}
