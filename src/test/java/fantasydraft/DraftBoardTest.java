package fantasydraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DraftBoardTest {

    private DraftBoard draft;

    @BeforeEach
    void setUp() {
        draft = new DraftBoard(Arrays.asList("Alpha", "Bravo", "Charlie"), 2);
    }

    @Test
    void boardIsRankedBestFirst() {
        List<Athlete> board = draft.rankedBoard();
        assertEquals(48, board.size());
        for (int i = 1; i < board.size(); i++) {
            assertTrue(board.get(i - 1).getProjectedPoints() >= board.get(i).getProjectedPoints());
        }
    }

    @Test
    void positionFilterOnlyReturnsThatPosition() {
        for (Athlete a : draft.rankedBoard("k")) {
            assertEquals("K", a.getPosition());
        }
        assertEquals(4, draft.rankedBoard("K").size());
    }

    @Test
    void snakeDraftOrder() {
        // Round 1: Alpha, Bravo, Charlie. Round 2: Charlie, Bravo, Alpha.
        String[] expected = {"Alpha", "Bravo", "Charlie", "Charlie", "Bravo", "Alpha"};
        for (String name : expected) {
            assertEquals(name, draft.currentTeam().getTeamName());
            draft.autoPick();
        }
        assertTrue(draft.isDraftOver());
        assertNull(draft.currentTeam());
    }

    @Test
    void roundNumberAdvances() {
        assertEquals(1, draft.getRound());
        draft.autoPick();
        draft.autoPick();
        draft.autoPick();
        assertEquals(2, draft.getRound());
    }

    @Test
    void pickRemovesAthleteFromBoardAndAddsToRoster() {
        Athlete top = draft.rankedBoard().get(0);
        DraftTeam team = draft.makePick(top);
        assertEquals("Alpha", team.getTeamName());
        assertTrue(team.owns(top));
        assertEquals(47, draft.availableCount());
        assertNull(draft.findAvailable(top.getName()));
    }

    @Test
    void cannotPickTakenAthleteOrAfterDraftEnds() {
        Athlete top = draft.rankedBoard().get(0);
        draft.makePick(top);
        assertThrows(IllegalArgumentException.class, () -> draft.makePick(top));
        for (int i = 0; i < 5; i++) {
            draft.autoPick();
        }
        assertThrows(IllegalStateException.class, () -> draft.autoPick());
    }

    @Test
    void findAvailableMatchesPartialNamesOnlyWhenUnique() {
        assertNotNull(draft.findAvailable("mahomes"));
        assertNull(draft.findAvailable("josh"));      // Josh Allen and Josh Jacobs
        assertNull(draft.findAvailable("nobody"));
        assertNull(draft.findAvailable(""));
    }

    @Test
    void teamLookupIgnoresCase() {
        assertNotNull(draft.getTeam("bRaVo"));
        assertNull(draft.getTeam("Delta"));
    }

    @Test
    void invalidSetupIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DraftBoard(Arrays.asList("Solo"), 2));
        assertThrows(IllegalArgumentException.class, () -> new DraftBoard(Arrays.asList("A", "a"), 2));
        assertThrows(IllegalArgumentException.class, () -> new DraftBoard(Arrays.asList("A", "B"), 0));
        assertThrows(IllegalArgumentException.class,
                () -> new DraftBoard(Arrays.asList("A", "B", "C", "D", "E", "F", "G", "H"), 7));
    }

    @Test
    void standingsAreRankedByPoints() {
        draft.makePick(draft.findAvailable("Josh Allen"));      // Alpha
        draft.makePick(draft.findAvailable("Harrison Butker")); // Bravo
        List<DraftTeam> standings = draft.standings();
        assertEquals("Alpha", standings.get(0).getTeamName());
        assertEquals("Bravo", standings.get(1).getTeamName());
    }

    // ------------------------------------------------------------- trades

    private void draftSixPicks() {
        for (int i = 0; i < 6; i++) {
            draft.autoPick();
        }
    }

    @Test
    void tradeOffersAreReviewedNewestFirst() {
        draftSixPicks();
        Athlete a = draft.getTeam("Alpha").getRoster().get(0);
        Athlete b = draft.getTeam("Bravo").getRoster().get(0);
        Athlete c = draft.getTeam("Charlie").getRoster().get(0);
        draft.proposeTrade("Alpha", "Bravo", a.getName(), b.getName());
        TradeOffer second = draft.proposeTrade("Alpha", "Charlie", a.getName(), c.getName());
        assertEquals(2, draft.pendingOfferCount());
        assertEquals(second, draft.peekOffer());
        draft.rejectTopOffer();
        assertEquals(1, draft.pendingOfferCount());
        assertEquals("Bravo", draft.peekOffer().getToTeam().getTeamName());
    }

    @Test
    void acceptedTradeSwapsAthletes() {
        draftSixPicks();
        Athlete a = draft.getTeam("Alpha").getRoster().get(0);
        Athlete b = draft.getTeam("Bravo").getRoster().get(0);
        draft.proposeTrade("Alpha", "Bravo", a.getName(), b.getName());
        assertTrue(draft.acceptTopOffer());
        assertTrue(draft.getTeam("Alpha").owns(b));
        assertTrue(draft.getTeam("Bravo").owns(a));
        assertFalse(draft.getTeam("Alpha").owns(a));
        assertEquals(0, draft.pendingOfferCount());
    }

    @Test
    void staleOfferIsRemovedWithoutTrading() {
        draftSixPicks();
        Athlete a = draft.getTeam("Alpha").getRoster().get(0);
        Athlete b = draft.getTeam("Bravo").getRoster().get(0);
        Athlete c = draft.getTeam("Charlie").getRoster().get(0);
        draft.proposeTrade("Alpha", "Bravo", a.getName(), b.getName());  // older offer
        draft.proposeTrade("Alpha", "Charlie", a.getName(), c.getName()); // newer offer
        assertTrue(draft.acceptTopOffer());                   // Alpha's player a goes to Charlie
        assertFalse(draft.acceptTopOffer());                  // Alpha no longer owns a
        assertTrue(draft.getTeam("Charlie").owns(a));
        assertTrue(draft.getTeam("Bravo").owns(b));
    }

    @Test
    void badTradesAreRejected() {
        draftSixPicks();
        Athlete a = draft.getTeam("Alpha").getRoster().get(0);
        Athlete b = draft.getTeam("Bravo").getRoster().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> draft.proposeTrade("Alpha", "Alpha", a.getName(), a.getName()));
        assertThrows(IllegalArgumentException.class,
                () -> draft.proposeTrade("Alpha", "Delta", a.getName(), b.getName()));
        assertThrows(IllegalArgumentException.class,
                () -> draft.proposeTrade("Alpha", "Bravo", b.getName(), b.getName())); // Alpha lacks b
        assertEquals(0, draft.pendingOfferCount());
    }

    @Test
    void reviewingWithNoOffersThrows() {
        assertNull(draft.peekOffer());
        assertThrows(IllegalStateException.class, () -> draft.acceptTopOffer());
        assertThrows(IllegalStateException.class, () -> draft.rejectTopOffer());
    }
}
