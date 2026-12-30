CREATE TABLE outbox_events (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    aggregate_id   BIGINT       NOT NULL,
    routing_key    VARCHAR(100) NOT NULL,
    payload        TEXT         NOT NULL,
    correlation_id VARCHAR(50),
    created_at     DATETIME(6)  NOT NULL,
    sent_at        DATETIME(6)
);

CREATE INDEX idx_outbox_unsent ON outbox_events (sent_at, id);
