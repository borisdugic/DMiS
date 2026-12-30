package rs.reservations.reservation.events;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    List<OutboxEvent> findTop50BySentAtIsNullOrderByIdAsc();

    long countBySentAtIsNull();
}
