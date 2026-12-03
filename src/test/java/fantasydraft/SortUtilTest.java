package fantasydraft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class SortUtilTest {

    @Test
    void sortsAthletesBestFirst() {
        List<Athlete> list = new ArrayList<>(Arrays.asList(
                new Athlete("B", "RB", 100),
                new Athlete("A", "QB", 300),
                new Athlete("C", "WR", 200)));
        SortUtil.insertionSort(list);
        assertEquals("A", list.get(0).getName());
        assertEquals("C", list.get(1).getName());
        assertEquals("B", list.get(2).getName());
    }

    @Test
    void tiesAreBrokenByName() {
        List<Athlete> list = new ArrayList<>(Arrays.asList(
                new Athlete("Zed", "QB", 100),
                new Athlete("Amy", "RB", 100)));
        SortUtil.insertionSort(list);
        assertEquals("Amy", list.get(0).getName());
    }

    @Test
    void emptyAndSingleElementListsAreFine() {
        List<Athlete> empty = new ArrayList<>();
        SortUtil.insertionSort(empty);
        assertEquals(0, empty.size());
        List<Athlete> one = new ArrayList<>(Arrays.asList(new Athlete("A", "QB", 1)));
        SortUtil.insertionSort(one);
        assertEquals(1, one.size());
    }

    @Test
    void sortsIntegersToo() {
        List<Integer> nums = new ArrayList<>(Arrays.asList(5, 2, 9, 1, 5, 6));
        SortUtil.insertionSort(nums);
        assertEquals(Arrays.asList(1, 2, 5, 5, 6, 9), nums);
    }

    @Test
    void sortsTeamsByTotalPoints() {
        DraftTeam low = new DraftTeam("Low");
        low.addPick(new Athlete("A", "QB", 10));
        DraftTeam high = new DraftTeam("High");
        high.addPick(new Athlete("B", "QB", 50));
        List<DraftTeam> teams = new ArrayList<>(Arrays.asList(low, high));
        SortUtil.insertionSort(teams);
        assertEquals("High", teams.get(0).getTeamName());
    }
}
