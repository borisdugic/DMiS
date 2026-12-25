-- Evidencija zaduzenja studentskih racuna
CREATE TABLE zaduzenje
(
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    operacija_id        VARCHAR(36) NOT NULL UNIQUE,
    student_id          BIGINT NOT NULL,
    ispit_id            BIGINT NOT NULL,
    iznos               DECIMAL(10, 2) NOT NULL,
    datum_zaduzenja     DATETIME NOT NULL,
    novac_vracen        BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (student_id) REFERENCES student(id)
) ENGINE=InnoDB;