package rs.parcelis.entities;

/** Ishod provere jednog uslova ili cele lokacije. */
public enum Outcome {
    MEETS,
    FAILS,
    /** Podatak o lokaciji nije poznat, pa se ne može reći ni da ni ne. */
    UNKNOWN,
    /** Klijent nije zadao taj uslov. */
    NOT_REQUIRED
}
