package rs.parcelis.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static rs.parcelis.entities.Outcome.FAILS;
import static rs.parcelis.entities.Outcome.MEETS;
import static rs.parcelis.entities.Outcome.NOT_REQUIRED;
import static rs.parcelis.entities.Outcome.UNKNOWN;

import org.junit.jupiter.api.Test;

class OutcomeCalculatorTest {
    @Test
    void areaMustBeAtLeastTheMinimum() {
        assertEquals(MEETS, OutcomeCalculator.areaOutcome(5000, 6200));
        assertEquals(MEETS, OutcomeCalculator.areaOutcome(5000, 5000));
        assertEquals(FAILS, OutcomeCalculator.areaOutcome(5000, 4999));
    }

    @Test
    void priceMustBeAtMostTheMaximum() {
        assertEquals(MEETS, OutcomeCalculator.priceOutcome(300000, 285000));
        assertEquals(MEETS, OutcomeCalculator.priceOutcome(300000, 300000));
        assertEquals(FAILS, OutcomeCalculator.priceOutcome(300000, 300001));
    }

    @Test
    void truckAccessIsCheckedOnlyWhenRequired() {
        assertEquals(MEETS, OutcomeCalculator.truckAccessOutcome(true, TruckAccess.YES));
        assertEquals(FAILS, OutcomeCalculator.truckAccessOutcome(true, TruckAccess.NO));
        assertEquals(NOT_REQUIRED, OutcomeCalculator.truckAccessOutcome(false, TruckAccess.NO));
    }

    @Test
    void missingDataIsUnknown() {
        assertEquals(UNKNOWN, OutcomeCalculator.areaOutcome(5000, null));
        assertEquals(UNKNOWN, OutcomeCalculator.priceOutcome(300000, null));
        assertEquals(UNKNOWN, OutcomeCalculator.truckAccessOutcome(true, TruckAccess.UNKNOWN));
    }

    @Test
    void missingRequirementIsNotChecked() {
        assertEquals(NOT_REQUIRED, OutcomeCalculator.areaOutcome(null, 6200));
        assertEquals(NOT_REQUIRED, OutcomeCalculator.priceOutcome(null, null));
    }

    @Test
    void oneFailedRequirementFailsTheLocation() {
        assertEquals(FAILS, OutcomeCalculator.overallOutcome(MEETS, UNKNOWN, FAILS));
        assertEquals(UNKNOWN, OutcomeCalculator.overallOutcome(MEETS, UNKNOWN, NOT_REQUIRED));
        assertEquals(MEETS, OutcomeCalculator.overallOutcome(MEETS, MEETS, NOT_REQUIRED));
    }
}
