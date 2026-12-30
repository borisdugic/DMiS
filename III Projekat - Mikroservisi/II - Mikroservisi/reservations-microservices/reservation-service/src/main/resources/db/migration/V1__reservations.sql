-- Nema stranih ključeva ka resursima i korisnicima: oni su u DRUGIM bazama (catalog_db, users_db).
CREATE TABLE reservations (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    resource_id    BIGINT       NOT NULL,
    resource_name  VARCHAR(150) NOT NULL,
    user_id        BIGINT       NOT NULL,
    username       VARCHAR(50)  NOT NULL,
    user_full_name VARCHAR(100),
    user_email     VARCHAR(150),
    start_time     DATETIME(6)  NOT NULL,
    end_time       DATETIME(6)  NOT NULL,
    purpose        VARCHAR(500),
    status         VARCHAR(20)  NOT NULL,
    decided_by     VARCHAR(50),
    decision_note  VARCHAR(500),
    version        BIGINT       NOT NULL DEFAULT 0,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6)
);

CREATE INDEX idx_reservations_resource_time ON reservations (resource_id, start_time, end_time);
CREATE INDEX idx_reservations_user ON reservations (user_id);
CREATE INDEX idx_reservations_status ON reservations (status);

CREATE TABLE resource_locks (
    resource_id BIGINT PRIMARY KEY
);
