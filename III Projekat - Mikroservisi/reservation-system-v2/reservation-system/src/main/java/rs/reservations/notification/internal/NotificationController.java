package rs.reservations.notification.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Obaveštenja")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Poslednjih 50 poslatih obaveštenja (ADMIN)")
    public List<NotificationView> latest() {
        return service.latest().stream()
                .map(n -> new NotificationView(n.getId(), n.getReservationId(), n.getReservationStatus(),
                        n.getRecipientEmail(), n.getSubject(), n.getChannel(), n.getCreatedAt()))
                .toList();
    }

    public record NotificationView(Long id, Long reservationId, String reservationStatus, String recipientEmail,
                                   String subject, String channel, LocalDateTime createdAt) { }
}
