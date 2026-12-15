package rs.parcelis.dtos;

import java.time.Instant;

import rs.parcelis.entities.CaseStatus;
import rs.parcelis.entities.StatusChange;

public record StatusChangeResponse(CaseStatus newStatus, String changedBy, Instant changedAt, String comment) {
    public static StatusChangeResponse from(StatusChange statusChange) {
        return new StatusChangeResponse(
                statusChange.getNewStatus(),
                statusChange.getChangedBy(),
                statusChange.getChangedAt(),
                statusChange.getComment());
    }
}
