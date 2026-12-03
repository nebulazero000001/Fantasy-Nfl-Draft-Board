package fantasydraft;

import java.util.ArrayList;
import java.util.List;

/**
 * A team in the fantasy draft. A team owns a roster (an ordered {@link List} of athletes)
 * and can report how many points that roster is projected to score.
 *
 * <p>Teams are {@link Comparable}: the natural order is "best first" by total projected points,
 * so {@link SortUtil} can rank the standings.</p>
 */
public class DraftTeam implements Comparable<DraftTeam> {

    private final String teamName;
    private final List<Athlete> roster = new ArrayList<>();

    /**
     * Creates a team with an empty roster.
     *
     * @param teamName the team's display name
     */
    public DraftTeam(String teamName) {
        this.teamName = teamName;
    }

    /** @return the team's display name */
    public String getTeamName() {
        return teamName;
    }

    /** @return a copy of the roster in the order the athletes were added */
    public List<Athlete> getRoster() {
        return new ArrayList<>(roster);
    }

    /**
     * Adds an athlete to the end of the roster.
     *
     * @param athlete the athlete to add
     */
    public void addPick(Athlete athlete) {
        roster.add(athlete);
    }

    /**
     * Removes an athlete from the roster.
     *
     * @param athlete the athlete to remove
     * @return {@code true} if the athlete was on the roster
     */
    public boolean removePick(Athlete athlete) {
        return roster.remove(athlete);
    }

    /**
     * Checks whether this team owns an athlete.
     *
     * @param athlete the athlete to look for
     * @return {@code true} if the athlete is on this roster
     */
    public boolean owns(Athlete athlete) {
        return roster.contains(athlete);
    }

    /** @return the number of athletes on the roster */
    public int rosterSize() {
        return roster.size();
    }

    /**
     * Adds up the projected points of every athlete on the roster.
     *
     * @return the total projected points, or 0 for an empty roster
     */
    public double totalPoints() {
        double total = 0;
        for (Athlete a : roster) {
            total += a.getProjectedPoints();
        }
        return total;
    }

    /**
     * Counts how many athletes on the roster play a position.
     *
     * @param position the position abbreviation, such as QB (case does not matter)
     * @return the number of athletes at that position
     */
    public int countAtPosition(String position) {
        int count = 0;
        for (Athlete a : roster) {
            if (a.getPosition().equalsIgnoreCase(position)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Orders teams best first: more total points come first, and ties are broken by team name.
     *
     * @param other the team to compare against
     * @return a negative number if this team ranks ahead of {@code other}, positive if behind
     */
    @Override
    public int compareTo(DraftTeam other) {
        int byPoints = Double.compare(other.totalPoints(), this.totalPoints());
        if (byPoints != 0) {
            return byPoints;
        }
        return this.teamName.compareToIgnoreCase(other.teamName);
    }

    @Override
    public String toString() {
        return String.format("%s (%d players, %.1f pts)", teamName, roster.size(), totalPoints());
    }
}
