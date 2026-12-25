package rs.reservations.notification.internal;

import jakarta.persistence.*;
import rs.reservations.shared.BaseEntity;

/** Poslato obaveštenje (umesto pravog email servera – upisuje se u bazu i u log). */
@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {

    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    /** Status rezervacije o kome obaveštavamo. Par (reservation_id, reservation_status) je jedinstven. */
    @Column(name = "reservation_status", nullable = false, length = 20)
    private String reservationStatus;

    @Column(name = "recipient_email", nullable = false, length = 150)
    private String recipientEmail;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(nullable = false, length = 2000)
    private String body;

    /** LOCAL (događaj unutar aplikacije) ili RABBITMQ. */
    @Column(nullable = false, length = 20)
    private String channel;

    protected Notification() { }

    public Notification(Long reservationId, String reservationStatus, String recipientEmail,
                        String subject, String body, String channel) {
        this.reservationId = reservationId;
        this.reservationStatus = reservationStatus;
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
        this.channel = channel;
    }

    public Long getReservationId() { return reservationId; }
    public String getReservationStatus() { return reservationStatus; }
    public String getRecipientEmail() { return recipientEmail; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public String getChannel() { return channel; }
}
