package rs.reservations.statistics;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.reservations.reservation.ReservationStatus;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/statistics")
@Tag(name = "Statistika")
public class StatisticsController {

    private final ReservationStatistics statistics;

    public StatisticsController(ReservationStatistics statistics) {
        this.statistics = statistics;
    }

    // Vežba 8 - Pregled statistike promena statusa rezervacija.
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Pregled statistike rezervacija")
    public Map<ReservationStatus, Long> getStatistics() {
        return statistics.snapshot();
    }
}