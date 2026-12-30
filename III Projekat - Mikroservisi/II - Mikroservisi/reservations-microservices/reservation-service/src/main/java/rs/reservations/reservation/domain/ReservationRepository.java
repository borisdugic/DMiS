package rs.reservations.reservation.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Termini [start, end) se preklapaju ako start1 < end2 i end1 > start2. */
    @Query("""
            select case when count(r) > 0 then true else false end
            from Reservation r
            where r.resourceId = :resourceId
              and r.status in :statuses
              and r.startTime < :endTime
              and r.endTime > :startTime
            """)
    boolean existsOverlapping(@Param("resourceId") Long resourceId,
                              @Param("startTime") LocalDateTime startTime,
                              @Param("endTime") LocalDateTime endTime,
                              @Param("statuses") Collection<ReservationStatus> statuses);

    long countByUserIdAndStatusIn(Long userId, Collection<ReservationStatus> statuses);

    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    List<Reservation> findByStatusOrderByStartTimeAsc(ReservationStatus status);

    List<Reservation> findAllByOrderByStartTimeDesc();

    List<Reservation> findByStatusAndStartTimeLessThanEqual(
            ReservationStatus status, LocalDateTime time);

    List<Reservation> findByStatusAndEndTimeLessThanEqual(
            ReservationStatus status, LocalDateTime time);

    List<Reservation> findByResourceIdAndStatusInAndEndTimeAfterAndStartTimeBeforeOrderByStartTimeAsc(
            Long resourceId, Collection<ReservationStatus> statuses,
            LocalDateTime from, LocalDateTime to);

    List<Reservation> findByResourceIdAndStatusInAndStartTimeAfter(
            Long resourceId,
            Collection<ReservationStatus> statuses,
            LocalDateTime time);
}