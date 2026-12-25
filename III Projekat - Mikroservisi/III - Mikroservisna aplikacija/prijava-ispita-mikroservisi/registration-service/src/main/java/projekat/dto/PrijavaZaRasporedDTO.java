package projekat.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Podaci o prijavi potrebni za rasporedjivanje studenata.
public record PrijavaZaRasporedDTO(

        @NotNull
        @Positive
        Long prijavaId,

        @NotNull
        @Positive
        Long studentId
) {
}