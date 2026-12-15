package rs.parcelis.entities;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Promena stanja: ko je i kada poslao, vratio ili odobrio predmet. Redovi se samo dodaju. */
@Entity
public class StatusChange {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private CaseFile caseFile;

    @Enumerated(EnumType.STRING)
    private CaseStatus newStatus;

    private String changedBy;
    private Instant changedAt;
    private String comment;

    protected StatusChange() {
        // traži ga JPA
    }

    public StatusChange(CaseFile caseFile, CaseStatus newStatus, String changedBy, String comment) {
        this.caseFile = caseFile;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changedAt = Instant.now();
        this.comment = comment;
    }

    public CaseStatus getNewStatus() {
        return newStatus;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public String getComment() {
        return comment;
    }
}
