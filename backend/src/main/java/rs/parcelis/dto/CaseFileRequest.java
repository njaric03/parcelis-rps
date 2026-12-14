package rs.parcelis.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Unos predmeta. Version je verzija koju je korisnik otvorio; za nov predmet je prazna. */
public record CaseFileRequest(
        @NotBlank(message = "Upišite naziv.") @Size(max = 200, message = "Naziv je predugačak.") String name,
        @NotBlank(message = "Upišite klijenta.") @Size(max = 200, message = "Klijent je predugačak.") String client,
        @Positive(message = "Najmanja površina mora biti veća od nule.") Integer minArea,
        @Positive(message = "Najviša cena mora biti veća od nule.") Integer maxPrice,
        boolean truckAccessRequired,
        @Size(max = 1000, message = "Napomena je predugačka.") String note,
        Integer version) {

    @AssertTrue(message = "Zadajte bar jedan uslov: površinu, cenu ili pristup.")
    public boolean isAnyRequirementGiven() {
        return minArea != null || maxPrice != null || truckAccessRequired;
    }
}
