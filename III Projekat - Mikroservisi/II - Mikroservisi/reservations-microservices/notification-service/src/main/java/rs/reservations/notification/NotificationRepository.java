package rs.reservations.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByReservationIdAndReservationStatus(Long reservationId, String reservationStatus);

    List<Notification> findTop50ByOrderByIdDesc();

    List<Notification> findByReservationIdOrderByIdAsc(Long reservationId);
}
