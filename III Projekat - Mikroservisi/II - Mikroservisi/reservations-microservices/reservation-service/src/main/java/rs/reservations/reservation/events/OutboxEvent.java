package rs.reservations.reservation.events;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Transactional outbox: događaj se upisuje u bazu U ISTOJ TRANSAKCIJI kao i rezervacija.
 * Poseban posao (OutboxRelay) ga zatim šalje u RabbitMQ.
 * Ako RabbitMQ ne radi – događaj čeka u tabeli i ne gubi se.
 */
@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_id", nullable = false)
    private Long aggregateId;

    @Column(name = "routing_key", nullable = false, length = 100)
    private String routingKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "correlation_id", length = 50)
    private String correlationId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(Long aggregateId, String routingKey, String payload, String correlationId, LocalDateTime createdAt) {
        this.aggregateId = aggregateId;
        this.routingKey = routingKey;
        this.payload = payload;
        this.correlationId = correlationId;
        this.createdAt = createdAt;
    }

    public void markSent(LocalDateTime time) {
        this.sentAt = time;
    }

    public Long getId() { return id; }
    public Long getAggregateId() { return aggregateId; }
    public String getRoutingKey() { return routingKey; }
    public String getPayload() { return payload; }
    public String getCorrelationId() { return correlationId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getSentAt() { return sentAt; }
}
