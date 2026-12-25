-- Kreiranje tabele za prijave ispita
CREATE TABLE prijava_ispita
(
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id     BIGINT         NOT NULL,
    ispit_id       BIGINT         NOT NULL,
    ispitni_rok_id BIGINT         NOT NULL,
    sala_id        BIGINT,
    datum_prijave  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    naknada        DECIMAL(10, 2) NOT NULL,

    -- Sprecavanje dvostruke prijave istog ispita
    UNIQUE (student_id, ispit_id)
) ENGINE=InnoDB;