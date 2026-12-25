package rs.reservations.catalog.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.reservations.catalog.internal.CatalogDtos.*;
import rs.reservations.shared.PageResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Katalog resursa")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return service.findAllCategories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Nova kategorija (ADMIN)")
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return service.createCategory(request);
    }

    @GetMapping("/resources")
    @Operation(summary = "Pretraga resursa", description = "Svi filteri su opcioni: q, categoryId, minCapacity, activeOnly")
    public PageResponse<ResourceResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false, defaultValue = "true") Boolean activeOnly,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.search(q, categoryId, minCapacity, activeOnly, pageable);
    }

    /** Vraća i ETag zaglavlje = verzija reda. Klijent ga šalje nazad kao If-Match pri izmeni. */
    @GetMapping("/resources/{id}")
    public ResponseEntity<ResourceResponse> findById(@PathVariable Long id) {
        ResourceResponse r = service.findById(id);
        return ResponseEntity.ok().eTag("\"" + r.version() + "\"").body(r);
    }

    @PostMapping("/resources")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Nov resurs (ADMIN)")
    public ResourceResponse create(@Valid @RequestBody ResourceRequest request) {
        return service.create(request);
    }

    @PutMapping("/resources/{id}")
    @Operation(summary = "Izmena resursa (ADMIN)", description = "Opciono zaglavlje If-Match: \"<verzija>\" iz ETag-a")
    public ResponseEntity<ResourceResponse> update(@PathVariable Long id,
                                                   @RequestHeader(value = "If-Match", required = false) String ifMatch,
                                                   @Valid @RequestBody ResourceRequest request) {
        ResourceResponse r = service.update(id, request, parseVersion(ifMatch));
        return ResponseEntity.ok().eTag("\"" + r.version() + "\"").body(r);
    }

    @DeleteMapping("/resources/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deaktivacija resursa – soft delete (ADMIN)")
    public void deactivate(@PathVariable Long id) {
        service.deactivate(id);
    }

    private Long parseVersion(String ifMatch) {
        if (ifMatch == null || ifMatch.isBlank()) return null;
        String v = ifMatch.replace("W/", "").replace("\"", "").trim();
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            return -1L; // neispravan ETag nikad ne odgovara → 412
        }
    }
}
