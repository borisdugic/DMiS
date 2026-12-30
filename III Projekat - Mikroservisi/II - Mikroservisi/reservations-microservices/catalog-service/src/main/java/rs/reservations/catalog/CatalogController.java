package rs.reservations.catalog;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/categories")
    @Operation(summary = "Sve kategorije")
    public List<CatalogDtos.CategoryResponse> categories() {
        return service.categories();
    }

    @GetMapping("/resources")
    @Operation(summary = "Pretraga resursa")
    public List<CatalogDtos.ResourceResponse> search(@RequestParam(required = false) String q,
                                                     @RequestParam(required = false) Long categoryId,
                                                     @RequestParam(required = false) Integer minCapacity,
                                                     @RequestParam(defaultValue = "true") boolean activeOnly) {
        return service.search(q, categoryId, minCapacity, activeOnly);
    }

    @GetMapping("/resources/{id}")
    @Operation(summary = "Jedan resurs (ovaj endpoint poziva i reservation-service)")
    public CatalogDtos.ResourceResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/resources")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Novi resurs (ADMIN)")
    public CatalogDtos.ResourceResponse create(@Valid @RequestBody CatalogDtos.ResourceRequest request) {
        return service.create(request);
    }

    @PutMapping("/resources/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Izmena resursa (ADMIN)")
    public CatalogDtos.ResourceResponse update(@PathVariable Long id,
                                               @Valid @RequestBody CatalogDtos.ResourceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/resources/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deaktivacija resursa (ADMIN)")
    public void deactivate(@PathVariable Long id) {
        service.deactivate(id);
    }
}
