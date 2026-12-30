package rs.reservations.statistics;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ReservationStatistics {

    private final Map<String, Long> counters =
            new ConcurrentHashMap<>();

    public void increment(String status) {
        counters.merge(status, 1L, Long::sum);
    }

    public Map<String, Long> getStatistics() {
        return Map.copyOf(counters);
    }
}