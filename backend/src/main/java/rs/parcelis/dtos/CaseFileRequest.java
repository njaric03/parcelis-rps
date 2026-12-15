package rs.parcelis.dtos;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Unos predmeta. */
public record CaseFileRequest(
        @NotBlank(message = "Upišite naziv.") @Size(max = 200, message = "Naziv je predugačak.") String name,
        @NotBlank(message = "Upišite klijenta.") @Size(max = 200, message = "Klijent je predugačak.") String client,
        @Positive(message = "Najmanja površina mora biti veća od nule.") Integer minArea,
        @Positive(message = "Najviša cena mora biti veća od nule.") Integer maxPrice,
        boolean truckAccessRequired,
        @Size(max = 1000, message = "Napomena je predugačka.") String note) {

    @AssertTrue(message = "Zadajte bar jedan uslov: površinu, cenu ili pristup.")
    public boolean isAnyRequirementGiven() {
        return minArea != null || maxPrice != null || truckAccessRequired;
    }
}
