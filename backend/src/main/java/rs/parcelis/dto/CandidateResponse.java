package rs.parcelis.dto;

import rs.parcelis.model.Candidate;
import rs.parcelis.model.CaseFile;
import rs.parcelis.model.Outcome;
import rs.parcelis.model.OutcomeCalculator;
import rs.parcelis.model.TruckAccess;

/** Kandidat sa ishodima. Ishodi se ne čuvaju u bazi, nego se računaju pri svakom čitanju. */
public record CandidateResponse(Long locationId, String locationName, Integer area, Integer price,
        TruckAccess truckAccess, Outcome areaOutcome, Outcome priceOutcome, Outcome truckAccessOutcome,
        Outcome overallOutcome) {
    public static CandidateResponse from(Candidate candidate, CaseFile caseFile) {
        Outcome areaOutcome = OutcomeCalculator.areaOutcome(caseFile.getMinArea(), candidate.getArea());
        Outcome priceOutcome = OutcomeCalculator.priceOutcome(caseFile.getMaxPrice(), candidate.getPrice());
        Outcome truckAccessOutcome = OutcomeCalculator.truckAccessOutcome(
                caseFile.isTruckAccessRequired(), candidate.getTruckAccess());

        return new CandidateResponse(
                candidate.getLocation().getId(),
                candidate.getLocation().getName(),
                candidate.getArea(),
                candidate.getPrice(),
                candidate.getTruckAccess(),
                areaOutcome,
                priceOutcome,
                truckAccessOutcome,
                OutcomeCalculator.overallOutcome(areaOutcome, priceOutcome, truckAccessOutcome));
    }
}
