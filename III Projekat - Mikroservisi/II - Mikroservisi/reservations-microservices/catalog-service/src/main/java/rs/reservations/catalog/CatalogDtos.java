package rs.reservations.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record CategoryResponse(Long id, String name, String description) {
        static CategoryResponse from(Category c) {
            return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
        }
    }

    public record ResourceRequest(
            @NotBlank(message = "Naziv je obavezan") @Size(max = 150) String name,
            @NotBlank(message = "Inventarski broj je obavezan") @Size(max = 50) String inventoryCode,
            @Size(max = 500) String description,
            @Size(max = 150) String location,
            @Positive(message = "Kapacitet mora biti pozitivan") Integer capacity,
            @NotNull(message = "Kategorija je obavezna") Long categoryId) {
    }

    /** Ovo je javni ugovor servisa: ovaj JSON čita i reservation-service. */
    public record ResourceResponse(Long id, String name, String inventoryCode, String description, String location,
                                   Integer capacity, boolean active, Long categoryId, String categoryName, Long version) {
        static ResourceResponse from(Resource r) {
            return new ResourceResponse(r.getId(), r.getName(), r.getInventoryCode(), r.getDescription(),
                    r.getLocation(), r.getCapacity(), r.isActive(),
                    r.getCategory().getId(), r.getCategory().getName(), r.getVersion());
        }
    }
}
