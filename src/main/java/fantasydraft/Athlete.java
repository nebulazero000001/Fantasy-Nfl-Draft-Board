package fantasydraft;

import java.util.Locale;

/**
 * A football player who can be drafted.
 *
 * <p>The natural ordering of an {@code Athlete} (see {@link #compareTo(Athlete)}) is
 * "best first": players with more projected points come before players with fewer.
 * The custom sort in {@link SortUtil} relies on this ordering to rank the draft board.</p>
 */
public class Athlete implements Comparable<Athlete> {

    private final String name;
    private final String position;
    private final double projectedPoints;

    /**
     * Creates an athlete.
     *
     * @param name            the player's full name
     * @param position        the position abbreviation, such as QB, RB, WR, TE, or K
     * @param projectedPoints the fantasy points the player is projected to score
     */
    public Athlete(String name, String position, double projectedPoints) {
        this.name = name;
        this.position = position.toUpperCase(Locale.ROOT);
        this.projectedPoints = projectedPoints;
    }

    /** @return the player's full name */
    public String getName() {
        return name;
    }

    /** @return the position abbreviation in upper case */
    public String getPosition() {
        return position;
    }

    /** @return the projected fantasy points */
    public double getProjectedPoints() {
        return projectedPoints;
    }

    /**
     * Classifies the player into a value tier based on projected points.
     *
     * @return {@code "Elite"} for 300 or more points, {@code "Starter"} for 200 to 299.9,
     *         and {@code "Depth"} for anything lower
     */
    public String tier() {
        if (projectedPoints >= 300) {
            return "Elite";
        }
        if (projectedPoints >= 200) {
            return "Starter";
        }
        return "Depth";
    }

    /**
     * Builds a one-line description used by the console screens.
     *
     * @return text such as {@code "Josh Allen (QB) - 385.0 pts [Elite]"}
     */
    public String describe() {
        return String.format("%s (%s) - %.1f pts [%s]", name, position, projectedPoints, tier());
    }

    /**
     * Orders athletes best first: more projected points come first, and ties are broken
     * alphabetically by name so the order is always the same.
     *
     * @param other the athlete to compare against
     * @return a negative number if this athlete ranks ahead of {@code other}, a positive number
     *         if it ranks behind, and zero if they have the same points and name
     */
    @Override
    public int compareTo(Athlete other) {
        int byPoints = Double.compare(other.projectedPoints, this.projectedPoints);
        if (byPoints != 0) {
            return byPoints;
        }
        return this.name.compareToIgnoreCase(other.name);
    }

    /**
     * Two athletes are equal when they have the same name (ignoring case) and position.
     *
     * @param o the object to compare with
     * @return {@code true} if {@code o} is an athlete with the same name and position
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Athlete)) {
            return false;
        }
        Athlete other = (Athlete) o;
        return name.equalsIgnoreCase(other.name) && position.equals(other.position);
    }

    /**
     * Hash code consistent with {@link #equals(Object)}.
     *
     * @return a hash built from the lower-case name and the position
     */
    @Override
    public int hashCode() {
        return 31 * name.toLowerCase(Locale.ROOT).hashCode() + position.hashCode();
    }

    @Override
    public String toString() {
        return describe();
    }
}
