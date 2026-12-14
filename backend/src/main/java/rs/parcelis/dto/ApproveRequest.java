package rs.parcelis.dto;

import jakarta.validation.constraints.Size;

/** Odobravanje predmeta. Komentar nije obavezan. */
public record ApproveRequest(@Size(max = 1000, message = "Komentar je predugačak.") String comment) {
}
