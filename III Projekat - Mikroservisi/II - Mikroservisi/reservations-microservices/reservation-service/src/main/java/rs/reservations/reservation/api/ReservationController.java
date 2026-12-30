package rs.reservations.reservation.api;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rs.reservations.reservation.domain.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Nova rezervacija (status PENDING)")
    public ReservationDtos.ReservationResponse create(@Valid @RequestBody ReservationDtos.CreateReservationRequest request) {
        return service.create(request);
    }

    @GetMapping("/my")
    @Operation(summary = "Moje rezervacije")
    public List<ReservationDtos.ReservationResponse> mine() {
        return service.findMine();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Jedna rezervacija (vlasnik, APPROVER ili ADMIN)")
    public ReservationDtos.ReservationResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Otkazivanje (vlasnik ili ADMIN)")
    public ReservationDtos.ReservationResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('APPROVER','ADMIN')")
    @Operation(summary = "Sve rezervacije, opciono po statusu (APPROVER, ADMIN)")
    public List<ReservationDtos.ReservationResponse> search(@RequestParam(required = false) ReservationStatus status) {
        return service.search(status);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('APPROVER','ADMIN')")
    @Operation(summary = "Odobravanje (APPROVER, ADMIN)")
    public ReservationDtos.ReservationResponse approve(@PathVariable Long id,
                                                       @Valid @RequestBody(required = false) ReservationDtos.DecisionRequest request) {
        return service.approve(id, request == null ? null : request.note());
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('APPROVER','ADMIN')")
    @Operation(summary = "Odbijanje (APPROVER, ADMIN)")
    public ReservationDtos.ReservationResponse reject(@PathVariable Long id,
                                                      @Valid @RequestBody(required = false) ReservationDtos.DecisionRequest request) {
        return service.reject(id, request == null ? null : request.note());
    }

    @GetMapping("/resources/{resourceId}/occupied")
    @Operation(summary = "Zauzeti termini resursa u periodu")
    public List<ReservationDtos.SlotResponse> occupied(
            @PathVariable Long resourceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return service.occupiedSlots(resourceId, from, to);
    }
}
