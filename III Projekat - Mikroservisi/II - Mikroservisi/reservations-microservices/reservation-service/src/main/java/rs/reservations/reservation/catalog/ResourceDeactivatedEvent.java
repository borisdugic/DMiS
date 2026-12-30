package rs.reservations.reservation.catalog;

import java.time.LocalDateTime;

public record ResourceDeactivatedEvent(
        Long resourceId,
        String resourceName,
        LocalDateTime occurredAt) {

    public static final String EXCHANGE = "catalog.events";

    public static final String ROUTING_KEY = "resource.deactivated";
}