package rs.parcelis.dto;

import rs.parcelis.model.CaseFile;
import rs.parcelis.model.CaseStatus;

/** Red u spisku predmeta. */
public record CaseFileSummary(Long id, String name, String client, String analystName, int candidateCount,
        CaseStatus status) {
    public static CaseFileSummary from(CaseFile caseFile) {
        return new CaseFileSummary(
                caseFile.getId(),
                caseFile.getName(),
                caseFile.getClient(),
                caseFile.getAnalystName(),
                caseFile.getCandidates().size(),
                caseFile.getStatus());
    }
}
