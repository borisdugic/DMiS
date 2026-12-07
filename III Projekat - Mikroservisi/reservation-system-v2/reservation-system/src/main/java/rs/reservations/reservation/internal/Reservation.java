package rs.reservations.reservation.internal;

import jakarta.persistence.*;
import rs.reservations.catalog.CatalogApi.ResourceSummary;
import rs.reservations.reservation.ReservationStatus;
import rs.reservations.shared.BaseEntity;
import rs.reservations.shared.Exceptions.BusinessRuleException;
import rs.reservations.user.UserApi.UserSummary;

import java.time.LocalDateTime;

/**
 * Rezervacija.
 *
 * Primetite: NEMA @ManyToOne ka Resource ili AppUser. Modul reservation čuva samo
 * ID-jeve i kopiju podataka koji mu trebaju (naziv resursa, email korisnika).
 * Moduli se vezuju preko ID-a, a ne preko JPA veza – zato se kasnije lako razdvajaju.
 *
 * Promena statusa ide ISKLJUČIVO kroz metodu transitionTo(), koja čuva pravila mašine stanja.
 * Nema setStatus() – entitet sam brani svoja pravila ("bogat domenski model").
 */
@Entity
@Table(name = "reservations")
public class Reservation extends BaseEntity {

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "resource_name", nullable = false, length = 150)
    private String resourceName;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(name = "user_full_name", nullable = false, length = 120)
    private String userFullName;

    @Column(name = "user_email", nullable = false, length = 150)
    private String userEmail;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(length = 500)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "decided_by", length = 50)
    private String decidedBy;

    @Column(name = "decision_note", length = 500)
    private String decisionNote;

    protected Reservation() { }

    public static Reservation create(ResourceSummary resource, UserSummary user,
                                     LocalDateTime start, LocalDateTime end, String purpose) {
        Reservation r = new Reservation();
        r.resourceId = resource.id();
        r.resourceName = resource.name();
        r.userId = user.id();
        r.username = user.username();
        r.userFullName = user.fullName();
        r.userEmail = user.email();
        r.startTime = start;
        r.endTime = end;
        r.purpose = purpose;
        r.status = ReservationStatus.PENDING;
        return r;
    }

    /** Prelaz u novi status; vraća prethodni. Nedozvoljen prelaz → BusinessRuleException (409). */
    public ReservationStatus transitionTo(ReservationStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessRuleException("Rezervacija je u statusu " + status + " i ne može preći u " + target);
        }
        ReservationStatus previous = status;
        status = target;
        return previous;
    }

    public void recordDecision(String decidedBy, String note) {
        this.decidedBy = decidedBy;
        this.decisionNote = note;
    }

    public boolean isOwnedBy(Long userId) {
        return this.userId.equals(userId);
    }

    public Long getResourceId() { return resourceId; }
    public String getResourceName() { return resourceName; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getUserFullName() { return userFullName; }
    public String getUserEmail() { return userEmail; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getPurpose() { return purpose; }
    public ReservationStatus getStatus() { return status; }
    public String getDecidedBy() { return decidedBy; }
    public String getDecisionNote() { return decisionNote; }
}
