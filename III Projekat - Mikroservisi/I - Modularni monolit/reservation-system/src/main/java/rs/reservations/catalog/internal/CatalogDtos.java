package rs.reservations.catalog.internal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class CatalogDtos {

    private CatalogDtos() { }

    public record CategoryRequest(
            @NotBlank(message = "Naziv je obavezan") @Size(max = 100) String name,
            @Size(max = 500) String description) { }

    public record CategoryResponse(Long id, String name, String description) { }

    public record ResourceRequest(
            @NotBlank(message = "Naziv je obavezan") @Size(max = 150) String name,
            @NotBlank(message = "Inventarski broj je obavezan") @Size(max = 50) String inventoryCode,
            @Size(max = 1000) String description,
            @Size(max = 150) String location,
            @Min(value = 1, message = "Kapacitet mora biti bar 1") Integer capacity,
            @NotNull(message = "Kategorija je obavezna") Long categoryId,
            Integer floorNumber) { }

    public record ResourceResponse(
            Long id, String name, String inventoryCode, String description, String location,
            Integer capacity, boolean active, Long categoryId, String categoryName, Long version,
            Integer floorNumber) { }
}