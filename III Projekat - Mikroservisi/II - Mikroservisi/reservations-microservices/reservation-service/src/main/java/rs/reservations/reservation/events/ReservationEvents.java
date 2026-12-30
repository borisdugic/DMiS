package rs.reservations.reservation.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import rs.reservations.common.CorrelationIdFilter;
import rs.reservations.reservation.domain.Reservation;
import rs.reservations.reservation.domain.ReservationStatus;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Pravi događaj i upisuje ga u outbox. Poziva se iz ReservationService, unutar njegove transakcije.
 */
@Component
public class ReservationEvents {

    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public ReservationEvents(OutboxEventRepository outbox, ObjectMapper objectMapper, Clock clock) {
        this.outbox = outbox;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public void statusChanged(Reservation r, ReservationStatus previous, String note) {
        LocalDateTime now = LocalDateTime.now(clock);
        ReservationStatusChangedEvent event = new ReservationStatusChangedEvent(
                r.getId(), r.getResourceId(), r.getResourceName(), r.getUserId(), r.getUserEmail(), r.getUserFullName(),
                previous == null ? null : previous.name(), r.getStatus().name(),
                r.getStartTime(), r.getEndTime(), note, now, r.getResourceLocation());
        try {
            String json = objectMapper.writeValueAsString(event);
            outbox.save(new OutboxEvent(r.getId(), event.routingKey(), json, CorrelationIdFilter.current(), now));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Događaj nije moguće pretvoriti u JSON", e);
        }
    }
}