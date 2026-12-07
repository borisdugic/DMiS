-- Modul reservation.
-- Namerno NEMA stranog ključa ka resources ni users: moduli se vezuju preko ID-a,
-- da bi se u fazi 2 svaki modul mogao preseliti u svoju bazu.
CREATE TABLE reservations (
    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    resource_id    BIGINT       NOT NULL,
    resource_name  VARCHAR(150) NOT NULL,
    user_id        BIGINT       NOT NULL,
    username       VARCHAR(50)  NOT NULL,
    user_full_name VARCHAR(120) NOT NULL,
    user_email     VARCHAR(150) NOT NULL,
    start_time     DATETIME     NOT NULL,
    end_time       DATETIME     NOT NULL,
    purpose        VARCHAR(500),
    status         VARCHAR(20)  NOT NULL,
    decided_by     VARCHAR(50),
    decision_note  VARCHAR(500),
    version        BIGINT       NOT NULL DEFAULT 0,
    created_at     DATETIME,
    updated_at     DATETIME,
    created_by     VARCHAR(50),
    updated_by     VARCHAR(50)
);

-- Indeks za proveru preklapanja termina i za zakazani posao.
CREATE INDEX idx_reservations_resource_time ON reservations (resource_id, start_time, end_time);
CREATE INDEX idx_reservations_status ON reservations (status);
CREATE INDEX idx_reservations_user ON reservations (user_id);
