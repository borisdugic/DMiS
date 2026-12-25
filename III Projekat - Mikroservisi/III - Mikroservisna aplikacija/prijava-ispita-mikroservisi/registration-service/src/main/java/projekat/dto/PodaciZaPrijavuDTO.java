package projekat.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Podaci o ispitu potrebni za prijavu i odjavu.
public record PodaciZaPrijavuDTO(
        Long ispitId,
        String nazivIspita,
        Long ispitniRokId,
        LocalDate pocetakPrijave,
        LocalDate krajPrijave,
        LocalDateTime datumVreme,
        List<SalaDTO> sale,
        int ukupanKapacitet
) {

    // Podaci o sali dodeljenoj ispitu.
    public record SalaDTO(
            Long id,
            String naziv,
            int kapacitet
    ) {
    }
}