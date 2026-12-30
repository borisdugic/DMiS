package rs.reservations.reservation.catalog;

/**
 * Ono što reservation-service čita iz odgovora catalog-service-a.
 * Katalog vraća i druga polja (inventoryCode, location...) – ona se ignorišu ("tolerantan čitalac"),
 * pa katalog sme da dodaje nova polja bez lomljenja ovog servisa.
 */
public record ResourceInfo(Long id, String name, Integer capacity, boolean active, Long categoryId, String categoryName) {
}
