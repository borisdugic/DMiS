CREATE
DATABASE IF NOT EXISTS prijava_ispita_358
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE prijava_ispita_358;

CREATE TABLE student
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    broj_indeksa  VARCHAR(20)    NOT NULL UNIQUE,
    ime           VARCHAR(50)    NOT NULL,
    prezime       VARCHAR(50)    NOT NULL,
    stanje_racuna DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    version       BIGINT         NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE ispitni_rok
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv           VARCHAR(100) NOT NULL,
    pocetak_prijave DATE         NOT NULL,
    kraj_prijave    DATE         NOT NULL,
    pocetak_roka    DATE         NOT NULL,
    kraj_roka       DATE         NOT NULL
) ENGINE=InnoDB;

CREATE TABLE ispit
(
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv          VARCHAR(100) NOT NULL,
    nastavnik      VARCHAR(100) NOT NULL,
    datum_vreme    DATETIME     NOT NULL,
    ispitni_rok_id BIGINT       NOT NULL,
    version        BIGINT       NOT NULL DEFAULT 0,

    FOREIGN KEY (ispitni_rok_id) REFERENCES ispitni_rok (id)
) ENGINE=InnoDB;

CREATE TABLE sala
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv     VARCHAR(50) NOT NULL UNIQUE,
    kapacitet INT         NOT NULL DEFAULT 28,

    CHECK (kapacitet = 28)
) ENGINE=InnoDB;

CREATE TABLE ispit_sala
(
    ispit_id BIGINT NOT NULL,
    sala_id  BIGINT NOT NULL,

    PRIMARY KEY (ispit_id, sala_id),

    FOREIGN KEY (ispit_id) REFERENCES ispit (id),
    FOREIGN KEY (sala_id) REFERENCES sala (id)
) ENGINE=InnoDB;

CREATE TABLE prijava_ispita
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id    BIGINT         NOT NULL,
    ispit_id      BIGINT         NOT NULL,
    sala_id       BIGINT,
    datum_prijave DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    naknada       DECIMAL(10, 2) NOT NULL,

    UNIQUE (student_id, ispit_id),

    FOREIGN KEY (student_id) REFERENCES student (id),
    FOREIGN KEY (ispit_id) REFERENCES ispit (id),
    FOREIGN KEY (ispit_id, sala_id)
        REFERENCES ispit_sala (ispit_id, sala_id)
) ENGINE=InnoDB;