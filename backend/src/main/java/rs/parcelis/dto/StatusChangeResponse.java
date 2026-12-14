package rs.parcelis.dto;

import java.time.Instant;

import rs.parcelis.model.CaseStatus;
import rs.parcelis.model.StatusChange;

public record StatusChangeResponse(CaseStatus newStatus, String changedBy, Instant changedAt, String comment) {
    public static StatusChangeResponse from(StatusChange statusChange) {
        return new StatusChangeResponse(
                statusChange.getNewStatus(),
                statusChange.getChangedBy(),
                statusChange.getChangedAt(),
                statusChange.getComment());
    }
}
