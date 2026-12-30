package rs.reservations.reservation.catalog;

/**
 * Ono što reservation-service čita iz odgovora catalog-service-a.
 */
public record ResourceInfo(
        Long id,
        String name,
        Integer capacity,
        boolean active,
        Long categoryId,
        String categoryName,
        String location
) {
}