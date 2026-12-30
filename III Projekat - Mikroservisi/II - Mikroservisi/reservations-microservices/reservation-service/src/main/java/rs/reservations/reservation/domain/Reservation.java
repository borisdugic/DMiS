package rs.reservations.reservation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import rs.reservations.common.BusinessRuleException;

import java.time.LocalDateTime;

/**
 * Rezervacija ima SAMO ID-jeve resursa i korisnika
 * (nema @ManyToOne – oni su u drugim servisima/bazama)
 * i KOPIJU podataka koji joj trebaju za prikaz i obaveštenja
 * (naziv i lokacija resursa, ime i email korisnika).
 */
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "resource_name", nullable = false, length = 150)
    private String resourceName;

    @Column(name = "resource_location", length = 150)
    private String resourceLocation;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(name = "user_full_name", length = 100)
    private String userFullName;

    @Column(name = "user_email", length = 150)
    private String userEmail;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(length = 500)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status = ReservationStatus.PENDING;

    @Column(name = "decided_by", length = 50)
    private String decidedBy;

    @Column(name = "decision_note", length = 500)
    private String decisionNote;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected Reservation() {
    }

    public Reservation(Long resourceId, String resourceName,
                       String resourceLocation, Long userId,
                       String username, String userFullName,
                       String userEmail, LocalDateTime startTime,
                       LocalDateTime endTime, String purpose) {
        this.resourceId = resourceId;
        this.resourceName = resourceName;
        this.resourceLocation = resourceLocation;
        this.userId = userId;
        this.username = username;
        this.userFullName = userFullName;
        this.userEmail = userEmail;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** Jedino mesto gde se menja status – nedozvoljen prelaz nije moguć. */
    public ReservationStatus transitionTo(ReservationStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessRuleException(
                    "Prelaz " + status + " → " + target + " nije dozvoljen");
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

    public Long getId() { return id; }
    public Long getResourceId() { return resourceId; }
    public String getResourceName() { return resourceName; }
    public String getResourceLocation() { return resourceLocation; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
}