package rs.reservations.reservation.domain;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ResourceLockRepository extends JpaRepository<ResourceLock, Long> {

    /** Napravi red za resurs ako ne postoji (ako postoji – ne radi ništa). */
    @Modifying
    @Query(value = "INSERT IGNORE INTO resource_locks (resource_id) VALUES (:resourceId)", nativeQuery = true)
    void ensureExists(@Param("resourceId") Long resourceId);

    /** SELECT ... FOR UPDATE: druga transakcija za isti resurs čeka dok se ova ne završi. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from ResourceLock l where l.resourceId = :resourceId")
    Optional<ResourceLock> lock(@Param("resourceId") Long resourceId);
}
