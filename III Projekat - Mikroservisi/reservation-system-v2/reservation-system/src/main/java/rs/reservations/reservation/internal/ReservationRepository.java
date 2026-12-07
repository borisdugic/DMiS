package rs.reservations.reservation.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.reservations.reservation.ReservationStatus;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

    /**
     * Da li se termin [start, end) preklapa sa nekom rezervacijom koja drži resurs?
     * Dva intervala se preklapaju ako: postojeći.start < novi.end  I  postojeći.end > novi.start.
     * (Rezervacija 10–12 i 12–14 se NE preklapaju.)
     */
    @Query("""
            SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
            FROM Reservation r
            WHERE r.resourceId = :resourceId
              AND r.status IN :statuses
              AND r.startTime < :end
              AND r.endTime > :start
            """)
    boolean existsOverlapping(@Param("resourceId") Long resourceId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end,
                              @Param("statuses") Collection<ReservationStatus> statuses);

    long countByUserIdAndStatusIn(Long userId, Collection<ReservationStatus> statuses);

    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    /** Za zakazani posao: npr. sve APPROVED kojima je počeo termin. */
    List<Reservation> findByStatusAndStartTimeLessThanEqual(ReservationStatus status, LocalDateTime time);

    List<Reservation> findByStatusAndEndTimeLessThanEqual(ReservationStatus status, LocalDateTime time);

    /**
     * Projekcija: iz baze se čitaju samo 4 kolone, a ne ceo entitet.
     * Spring Data sam pravi objekat koji implementira ovaj interfejs.
     */
    interface ReservationSlot {
        Long getId();
        LocalDateTime getStartTime();
        LocalDateTime getEndTime();
        ReservationStatus getStatus();
    }

    List<ReservationSlot> findByResourceIdAndStatusInAndEndTimeAfterOrderByStartTime(
            Long resourceId, Collection<ReservationStatus> statuses, LocalDateTime after);
}
