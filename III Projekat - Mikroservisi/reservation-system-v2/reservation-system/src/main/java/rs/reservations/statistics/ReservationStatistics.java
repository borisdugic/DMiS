package rs.reservations.statistics;

import org.springframework.stereotype.Component;
import rs.reservations.reservation.ReservationStatus;
import rs.reservations.reservation.ReservationStatusChangedEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Component
public class ReservationStatistics {

    // Broj promena za svaki status rezervacije.
    private final ConcurrentHashMap<ReservationStatus, AtomicLong> counters =
            new ConcurrentHashMap<>();

    // Evidentiranje promene statusa rezervacije.
    public void record(ReservationStatusChangedEvent event) {
        counters.computeIfAbsent(event.newStatus(),
                status -> new AtomicLong()).incrementAndGet();
    }

    // Vraćanje trenutnog stanja statistike.
    public Map<ReservationStatus, Long> snapshot() {
        return counters.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().get()
                ));
    }
}