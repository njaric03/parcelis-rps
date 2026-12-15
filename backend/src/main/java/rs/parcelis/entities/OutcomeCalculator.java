package rs.parcelis.entities;

import java.util.List;

/**
 * Pravila po kojima lokacija odgovara zahtevu klijenta. Čista Java, bez Spring-a i baze, pa se lako testira.
 * Nepoznat podatak nikad nije „zadovoljava”.
 */
public final class OutcomeCalculator {
    private OutcomeCalculator() {
    }

    public static Outcome areaOutcome(Integer minArea, Integer area) {
        if (minArea == null) {
            return Outcome.NOT_REQUIRED;
        }
        if (area == null) {
            return Outcome.UNKNOWN;
        }
        return area >= minArea ? Outcome.MEETS : Outcome.FAILS;
    }

    public static Outcome priceOutcome(Integer maxPrice, Integer price) {
        if (maxPrice == null) {
            return Outcome.NOT_REQUIRED;
        }
        if (price == null) {
            return Outcome.UNKNOWN;
        }
        return price <= maxPrice ? Outcome.MEETS : Outcome.FAILS;
    }

    public static Outcome truckAccessOutcome(boolean required, TruckAccess truckAccess) {
        if (!required) {
            return Outcome.NOT_REQUIRED;
        }
        return switch (truckAccess) {
            case YES -> Outcome.MEETS;
            case NO -> Outcome.FAILS;
            case UNKNOWN -> Outcome.UNKNOWN;
        };
    }

    /** Jedan neispunjen uslov obara celu lokaciju; ako takvog nema, presuđuje nepoznat podatak. */
    public static Outcome overallOutcome(Outcome... outcomes) {
        List<Outcome> all = List.of(outcomes);
        if (all.contains(Outcome.FAILS)) {
            return Outcome.FAILS;
        }
        if (all.contains(Outcome.UNKNOWN)) {
            return Outcome.UNKNOWN;
        }
        return Outcome.MEETS;
    }
}
