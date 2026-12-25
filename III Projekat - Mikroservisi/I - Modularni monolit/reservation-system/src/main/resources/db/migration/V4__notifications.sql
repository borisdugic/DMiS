-- Modul notification. Jedinstven par (reservation_id, reservation_status) = zaštita od duplikata.
CREATE TABLE notifications (
    id                 BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    reservation_id     BIGINT        NOT NULL,
    reservation_status VARCHAR(20)   NOT NULL,
    recipient_email    VARCHAR(150)  NOT NULL,
    subject            VARCHAR(200)  NOT NULL,
    body               VARCHAR(2000) NOT NULL,
    channel            VARCHAR(20)   NOT NULL,
    version            BIGINT        NOT NULL DEFAULT 0,
    created_at         DATETIME,
    updated_at         DATETIME,
    created_by         VARCHAR(50),
    updated_by         VARCHAR(50),
    CONSTRAINT uq_notifications_reservation_status UNIQUE (reservation_id, reservation_status)
);
