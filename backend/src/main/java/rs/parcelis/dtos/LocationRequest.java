package rs.parcelis.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import rs.parcelis.entities.TruckAccess;

/** Unos lokacije. */
public record LocationRequest(
        @NotBlank(message = "Upišite naziv.") @Size(max = 200, message = "Naziv je predugačak.") String name,
        @Positive(message = "Površina mora biti veća od nule.") Integer area,
        @Positive(message = "Cena mora biti veća od nule.") Integer price,
        @NotNull(message = "Izaberite pristup za kamione.") TruckAccess truckAccess,
        @NotNull(message = "Označite mesto na karti.") Double latitude,
        @NotNull(message = "Označite mesto na karti.") Double longitude,
        @Size(max = 1000, message = "Napomena je predugačka.") String note) {
}
