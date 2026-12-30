package rs.reservations.reservation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Pomoćni red po resursu, samo za zaključavanje.
 * U monolitu smo zaključavali red resursa u katalogu; sada je katalog u drugoj bazi,
 * pa reservation-service zaključava SVOJ red za taj resurs.
 */
@Entity
@Table(name = "resource_locks")
public class ResourceLock {

    @Id
    @Column(name = "resource_id")
    private Long resourceId;

    protected ResourceLock() {
    }

    public Long getResourceId() { return resourceId; }
}
