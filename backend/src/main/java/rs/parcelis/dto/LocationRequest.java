package rs.parcelis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import rs.parcelis.model.TruckAccess;

/** Unos lokacije. Version je verzija koju je korisnik otvorio; za novu lokaciju je prazna. */
public record LocationRequest(
        @NotBlank(message = "Upišite naziv.") @Size(max = 200, message = "Naziv je predugačak.") String name,
        @Positive(message = "Površina mora biti veća od nule.") Integer area,
        @Positive(message = "Cena mora biti veća od nule.") Integer price,
        @NotNull(message = "Izaberite pristup za kamione.") TruckAccess truckAccess,
        @NotNull(message = "Označite mesto na karti.") Double latitude,
        @NotNull(message = "Označite mesto na karti.") Double longitude,
        @Size(max = 1000, message = "Napomena je predugačka.") String note,
        Integer version) {
}
