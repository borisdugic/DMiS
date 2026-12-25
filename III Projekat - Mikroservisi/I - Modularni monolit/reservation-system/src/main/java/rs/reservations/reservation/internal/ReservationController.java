package rs.reservations.reservation.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.reservations.catalog.CatalogApi.ResourceSummary;
import rs.reservations.reservation.ReservationStatus;
import rs.reservations.reservation.internal.ReservationDtos.CreateReservationRequest;
import rs.reservations.reservation.internal.ReservationDtos.DecisionRequest;
import rs.reservations.reservation.internal.ReservationDtos.ReservationResponse;
import rs.reservations.reservation.internal.ReservationRepository.ReservationSlot;
import rs.reservations.shared.PageResponse;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Rezervacije")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Nova rezervacija (status PENDING)")
    public ReservationResponse create(@Valid @RequestBody CreateReservationRequest request) {
        return service.create(request);
    }

    @GetMapping("/reservations/my")
    @Operation(summary = "Moje rezervacije")
    public List<ReservationResponse> mine() {
        return service.findMine();
    }

    // Vežba 7 – Pregled slobodnih resursa u zadatom terminu.
    @GetMapping("/reservations/availability")
    @Operation(summary = "Slobodni resursi u zadatom terminu")
    public List<ResourceSummary> availability(
            @RequestParam(required = false) Long categoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        return service.findAvailableResources(categoryId, from, to);
    }

    @GetMapping("/reservations/{id}")
    public ReservationResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/reservations")
    @Operation(summary = "Pretraga svih rezervacija (APPROVER, ADMIN)",
            description = "Filteri: status, resourceId, from, to (format 2026-11-05T10:00:00)")
    public PageResponse<ReservationResponse> search(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) Long resourceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.search(status, resourceId, from, to, pageable);
    }

    @PostMapping("/reservations/{id}/approve")
    @Operation(summary = "Odobri (APPROVER, ADMIN)")
    public ReservationResponse approve(@PathVariable Long id, @Valid @RequestBody(required = false) DecisionRequest body) {
        return service.approve(id, body == null ? null : body.note());
    }

    @PostMapping("/reservations/{id}/reject")
    @Operation(summary = "Odbij (APPROVER, ADMIN)")
    public ReservationResponse reject(@PathVariable Long id, @Valid @RequestBody(required = false) DecisionRequest body) {
        return service.reject(id, body == null ? null : body.note());
    }

    @PostMapping("/reservations/{id}/cancel")
    @Operation(summary = "Otkaži (vlasnik ili ADMIN)")
    public ReservationResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @GetMapping("/resources/{resourceId}/occupied")
    @Operation(summary = "Zauzeti termini resursa od sada nadalje")
    public List<ReservationSlot> occupied(@PathVariable Long resourceId) {
        return service.occupiedSlots(resourceId);
    }
}