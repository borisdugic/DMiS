-- Kreiranje tabele za cuvanje podataka o studentima
CREATE TABLE student
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    broj_indeksa  VARCHAR(20)    NOT NULL UNIQUE,
    ime           VARCHAR(50)    NOT NULL,
    prezime       VARCHAR(50)    NOT NULL,
    stanje_racuna DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    version       BIGINT         NOT NULL DEFAULT 0
) ENGINE=InnoDB;