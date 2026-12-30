package rs.reservations.notification;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class NotificationController {

    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    public record NotificationResponse(Long id, Long reservationId, String reservationStatus, String recipient,
                                       String subject, String channel, LocalDateTime createdAt) {
        static NotificationResponse from(Notification n) {
            return new NotificationResponse(n.getId(), n.getReservationId(), n.getReservationStatus(),
                    n.getRecipient(), n.getSubject(), n.getChannel(), n.getCreatedAt());
        }
    }

    @GetMapping
    @Operation(summary = "Poslednjih 50 obaveštenja (ADMIN)")
    public List<NotificationResponse> latest() {
        return repository.findTop50ByOrderByIdDesc().stream().map(NotificationResponse::from).toList();
    }

    @GetMapping("/reservation/{reservationId}")
    @Operation(summary = "Obaveštenja za jednu rezervaciju (ADMIN)")
    public List<NotificationResponse> forReservation(@PathVariable Long reservationId) {
        return repository.findByReservationIdOrderByIdAsc(reservationId).stream()
                .map(NotificationResponse::from).toList();
    }
}
