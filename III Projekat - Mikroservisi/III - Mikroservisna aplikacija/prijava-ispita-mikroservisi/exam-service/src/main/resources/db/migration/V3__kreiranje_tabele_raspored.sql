-- Evidencija rasporedjivanja studenata po salama
CREATE TABLE raspored
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    prijava_id  BIGINT NOT NULL UNIQUE,
    student_id  BIGINT NOT NULL,
    ispit_id    BIGINT NOT NULL,
    sala_id     BIGINT NOT NULL,

    UNIQUE (student_id, ispit_id),

    FOREIGN KEY (ispit_id, sala_id)
        REFERENCES ispit_sala (ispit_id, sala_id)
) ENGINE=InnoDB;