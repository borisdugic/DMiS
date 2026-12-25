package rs.reservations.notification.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByReservationIdAndReservationStatus(Long reservationId, String reservationStatus);

    List<Notification> findByReservationIdOrderByIdAsc(Long reservationId);

    List<Notification> findTop50ByOrderByIdDesc();
}
