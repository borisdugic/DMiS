package rs.reservations.statistics;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/statistics")
public class StatisticsController {

    private final ReservationStatistics statistics;

    public StatisticsController(ReservationStatistics statistics) {
        this.statistics = statistics;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Long> getStatistics() {
        return statistics.getStatistics();
    }
}