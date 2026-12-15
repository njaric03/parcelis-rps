package rs.parcelis.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CandidateTest {
    private final Location location = new Location();
    private final Candidate candidate = new Candidate(new CaseFile("analiticar", "Ana Petrović"), location);

    @BeforeEach
    void setUp() {
        location.setPrice(285000);
        location.setTruckAccess(TruckAccess.YES);
    }

    @Test
    void readsLocationBeforeCopying() {
        location.setPrice(310000);

        assertEquals(310000, candidate.getPrice());
    }

    @Test
    void keepsCopiedDataWhenLocationChanges() {
        candidate.copyLocationData();
        location.setPrice(310000);
        location.setArea(6200);

        assertEquals(285000, candidate.getPrice());
        assertNull(candidate.getArea());
    }

    @Test
    void readsLocationAgainAfterClearing() {
        candidate.copyLocationData();
        candidate.clearCopiedData();
        location.setPrice(310000);

        assertEquals(310000, candidate.getPrice());
    }
}
