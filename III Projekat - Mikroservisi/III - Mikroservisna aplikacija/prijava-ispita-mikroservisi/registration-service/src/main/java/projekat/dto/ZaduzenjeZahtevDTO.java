package projekat.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// Podaci potrebni za evidentiranje zaduzenja studenta.
public record ZaduzenjeZahtevDTO(

        @NotBlank(message = "Identifikator operacije je obavezan.")
        @Size(min = 36, max = 36)
        String operacijaId,

        @NotNull(message = "Identifikator ispita je obavezan.")
        @Positive(message = "Identifikator ispita mora biti pozitivan.")
        Long ispitId,

        @NotNull(message = "Iznos je obavezan.")
        @DecimalMin(value = "0.01")
        @Digits(integer = 8, fraction = 2)
        BigDecimal iznos
) {
}
