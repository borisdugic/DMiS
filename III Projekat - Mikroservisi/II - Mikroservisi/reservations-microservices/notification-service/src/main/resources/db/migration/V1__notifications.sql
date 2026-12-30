CREATE TABLE notifications (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id     BIGINT        NOT NULL,
    reservation_status VARCHAR(20)   NOT NULL,
    recipient          VARCHAR(150)  NOT NULL,
    subject            VARCHAR(200)  NOT NULL,
    body               VARCHAR(2000) NOT NULL,
    channel            VARCHAR(20)   NOT NULL,
    created_at         DATETIME(6)   NOT NULL,
    -- idempotentnost: jedno obaveštenje po rezervaciji i statusu
    CONSTRAINT uk_notifications_reservation_status UNIQUE (reservation_id, reservation_status)
);
