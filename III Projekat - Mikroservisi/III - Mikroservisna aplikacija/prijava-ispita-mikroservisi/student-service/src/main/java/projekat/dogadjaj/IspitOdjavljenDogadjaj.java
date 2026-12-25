package projekat.dogadjaj;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// Dogadjaj koji nastaje nakon uspesne odjave ispita.
public record IspitOdjavljenDogadjaj(
        UUID dogadjajId,
        Long prijavaId,
        Long studentId,
        Long ispitId,
        Long salaId,
        BigDecimal naknada,
        LocalDateTime vremeDogadjaja
) {
}