package rs.parcelis.dto;

import jakarta.validation.constraints.NotNull;

/** Dodavanje lokacije u predmet. */
public record CandidateRequest(@NotNull(message = "Izaberite lokaciju.") Long locationId) {
}
