package rs.parcelis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Vraćanje predmeta na doradu. Komentar je obavezan, da analitičar zna šta da ispravi. */
public record ReturnForChangesRequest(
        @NotBlank(message = "Upišite šta treba ispraviti.")
        @Size(max = 1000, message = "Komentar je predugačak.") String comment) {
}
