-- Kreiranje tabele za ispitne rokove
CREATE TABLE ispitni_rok
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv           VARCHAR(100) NOT NULL,
    pocetak_prijave DATE         NOT NULL,
    kraj_prijave    DATE         NOT NULL,
    pocetak_roka    DATE         NOT NULL,
    kraj_roka       DATE         NOT NULL
) ENGINE=InnoDB;

-- Kreiranje tabele za ispite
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

-- Kreiranje tabele za sale
CREATE TABLE sala
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv     VARCHAR(50) NOT NULL UNIQUE,
    kapacitet INT         NOT NULL DEFAULT 28,

    CHECK (kapacitet = 28)
) ENGINE=InnoDB;

-- Povezivanje ispita i sala
CREATE TABLE ispit_sala
(
    ispit_id BIGINT NOT NULL,
    sala_id  BIGINT NOT NULL,

    PRIMARY KEY (ispit_id, sala_id),

    FOREIGN KEY (ispit_id) REFERENCES ispit (id),
    FOREIGN KEY (sala_id) REFERENCES sala (id)
) ENGINE=InnoDB;