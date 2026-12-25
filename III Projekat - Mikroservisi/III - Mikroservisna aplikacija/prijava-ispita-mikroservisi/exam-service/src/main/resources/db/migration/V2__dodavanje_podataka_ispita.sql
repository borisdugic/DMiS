-- Dodavanje ispitnih rokova
INSERT INTO ispitni_rok
(naziv, pocetak_prijave, kraj_prijave, pocetak_roka, kraj_roka)
VALUES
    ('Januarski 358', '2027-01-05', '2027-01-15', '2027-01-20', '2027-02-05'),
    ('Junski 358', '2027-06-01', '2027-06-10', '2027-06-15', '2027-06-30'),
    ('Avgustovski 358', '2027-08-10', '2027-08-20', '2027-08-25', '2027-09-05'),
    ('Septembarski 358', '2027-09-06', '2027-09-12', '2027-09-17', '2027-09-30');

-- Dodavanje ispita
INSERT INTO ispit
(naziv, nastavnik, datum_vreme, ispitni_rok_id)
VALUES
    ('Matematika 1 - 358', 'Milan Markovic', '2027-01-20 09:00:00', 1),
    ('Matematika 2 - 358', 'Milan Markovic', '2027-01-22 10:00:00', 1),
    ('Programiranje 1 - 358', 'Petar Petrovic', '2027-01-24 12:00:00', 1),
    ('Programiranje 2 - 358', 'Petar Petrovic', '2027-01-26 09:00:00', 1),
    ('Baze podataka - 358', 'Ana Jovanovic', '2027-01-28 10:00:00', 1),
    ('Operativni sistemi - 358', 'Nikola Nikolic', '2027-01-30 12:00:00', 1),
    ('Racunarske mreze - 358', 'Jelena Jelic', '2027-02-02 09:00:00', 1),
    ('Baze podataka - 358', 'Ana Jovanovic', '2027-06-20 10:00:00', 2),
    ('Programiranje 1 - 358', 'Petar Petrovic', '2027-08-28 09:00:00', 3),
    ('Matematika 1 - 358', 'Milan Markovic', '2027-09-20 10:00:00', 4);

-- Dodavanje sala kapaciteta 28 mesta
INSERT INTO sala (naziv, kapacitet)
VALUES
    ('Sala 1 - 358', 28),
    ('Sala 2 - 358', 28),
    ('Sala 3 - 358', 28),
    ('Sala 4 - 358', 28);

-- Dodeljivanje sala ispitima
INSERT INTO ispit_sala (ispit_id, sala_id)
VALUES
    (1, 1),
    (2, 1),
    (2, 2),
    (3, 2),
    (4, 3),
    (5, 3),
    (5, 4),
    (6, 4),
    (7, 1),
    (8, 2),
    (9, 3),
    (10, 4);