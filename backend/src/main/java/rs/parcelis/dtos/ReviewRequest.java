package rs.parcelis.dtos;

import jakarta.validation.constraints.Size;

/** Odluka kontrolora. Da je komentar obavezan pri vraćanju na doradu proverava CaseFileService. */
public record ReviewRequest(@Size(max = 1000, message = "Komentar je predugačak.") String comment) {
}
