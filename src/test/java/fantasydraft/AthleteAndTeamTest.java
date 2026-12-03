package fantasydraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AthleteAndTeamTest {

    @Test
    void tierDependsOnPoints() {
        assertEquals("Elite", new Athlete("A", "QB", 300).tier());
        assertEquals("Starter", new Athlete("B", "RB", 250).tier());
        assertEquals("Depth", new Athlete("C", "WR", 199.9).tier());
    }

    @Test
    void positionIsUpperCased() {
        assertEquals("QB", new Athlete("A", "qb", 1).getPosition());
    }

    @Test
    void equalAthletesHaveEqualHashCodes() {
        Athlete a = new Athlete("Josh Allen", "QB", 300);
        Athlete b = new Athlete("josh allen", "qb", 10);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void compareToPutsHigherPointsFirst() {
        Athlete high = new Athlete("A", "QB", 300);
        Athlete low = new Athlete("B", "QB", 100);
        assertTrue(high.compareTo(low) < 0);
        assertTrue(low.compareTo(high) > 0);
    }

    @Test
    void teamTotalsAndCounts() {
        DraftTeam team = new DraftTeam("T");
        assertEquals(0.0, team.totalPoints(), 0.0001);
        team.addPick(new Athlete("A", "QB", 100));
        team.addPick(new Athlete("B", "RB", 50.5));
        team.addPick(new Athlete("C", "RB", 20));
        assertEquals(170.5, team.totalPoints(), 0.0001);
        assertEquals(2, team.countAtPosition("rb"));
        assertEquals(3, team.rosterSize());
    }

    @Test
    void removePickWorks() {
        DraftTeam team = new DraftTeam("T");
        Athlete a = new Athlete("A", "QB", 100);
        team.addPick(a);
        assertTrue(team.owns(a));
        assertTrue(team.removePick(a));
        assertFalse(team.owns(a));
        assertFalse(team.removePick(a));
    }
}
