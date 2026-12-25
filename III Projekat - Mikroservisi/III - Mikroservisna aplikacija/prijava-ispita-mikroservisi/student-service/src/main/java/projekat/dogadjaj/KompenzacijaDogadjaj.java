package projekat.dogadjaj;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// Dogadjaj za povracaj novca nakon neuspesne prijave ispita.
public record KompenzacijaDogadjaj(
        UUID dogadjajId,
        String operacijaId,
        Long studentId,
        Long ispitId,
        BigDecimal naknada,
        LocalDateTime vremeDogadjaja
) {
}
