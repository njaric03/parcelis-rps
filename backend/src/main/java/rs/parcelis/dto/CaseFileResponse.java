package rs.parcelis.dto;

import java.util.List;

import rs.parcelis.model.CaseFile;
import rs.parcelis.model.CaseStatus;

/** Ceo predmet, sa kandidatima i promenama stanja. */
public record CaseFileResponse(Long id, String name, String client, Integer minArea, Integer maxPrice,
        boolean truckAccessRequired, String note, CaseStatus status, String analystUsername, String analystName,
        List<CandidateResponse> candidates, List<StatusChangeResponse> statusChanges, int version) {
    public static CaseFileResponse from(CaseFile caseFile) {
        return new CaseFileResponse(
                caseFile.getId(),
                caseFile.getName(),
                caseFile.getClient(),
                caseFile.getMinArea(),
                caseFile.getMaxPrice(),
                caseFile.isTruckAccessRequired(),
                caseFile.getNote(),
                caseFile.getStatus(),
                caseFile.getAnalystUsername(),
                caseFile.getAnalystName(),
                caseFile.getCandidates().stream()
                        .map(candidate -> CandidateResponse.from(candidate, caseFile))
                        .toList(),
                caseFile.getStatusChanges().stream()
                        .map(StatusChangeResponse::from)
                        .toList(),
                caseFile.getVersion());
    }
}
