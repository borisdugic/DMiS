USE prijava_ispita_358;

INSERT INTO student (broj_indeksa, ime, prezime, stanje_racuna)
VALUES
    ('358/2026', 'Marko', 'Markovic', 10000.00),
    ('358/2025', 'Petar', 'Petrovic', 5000.00),
    ('358/2024', 'Jovana', 'Jovanovic', 2000.00),
    ('358/2023', 'Nikola', 'Nikolic', 1300.00),
    ('358/2022', 'Milica', 'Milic', 1000.00),
    ('358/2021', 'Ana', 'Anic', 0.00);

INSERT INTO ispitni_rok
(naziv, pocetak_prijave, kraj_prijave, pocetak_roka, kraj_roka)
VALUES
    ('Januarski 358', '2027-01-05', '2027-01-15', '2027-01-20', '2027-02-05'),
    ('Junski 358', '2027-06-01', '2027-06-10', '2027-06-15', '2027-06-30'),
    ('Avgustovski 358', '2027-08-10', '2027-08-20', '2027-08-25', '2027-09-05'),
    ('Septembarski 358', '2027-09-06', '2027-09-12', '2027-09-17', '2027-09-30');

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

INSERT INTO sala (naziv, kapacitet)
VALUES
    ('Sala 1 - 358', 28),
    ('Sala 2 - 358', 28),
    ('Sala 3 - 358', 28),
    ('Sala 4 - 358', 28);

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

-- Dodavanje 50 studenata za testiranje konkurentnosti.
INSERT INTO student (broj_indeksa, ime, prezime, stanje_racuna)
VALUES
    ('35801/2026', 'Student1', 'Test358', 10000.00),
    ('35802/2026', 'Student2', 'Test358', 10000.00),
    ('35803/2026', 'Student3', 'Test358', 10000.00),
    ('35804/2026', 'Student4', 'Test358', 10000.00),
    ('35805/2026', 'Student5', 'Test358', 10000.00),
    ('35806/2026', 'Student6', 'Test358', 10000.00),
    ('35807/2026', 'Student7', 'Test358', 10000.00),
    ('35808/2026', 'Student8', 'Test358', 10000.00),
    ('35809/2026', 'Student9', 'Test358', 10000.00),
    ('35810/2026', 'Student10', 'Test358', 10000.00),
    ('35811/2026', 'Student11', 'Test358', 10000.00),
    ('35812/2026', 'Student12', 'Test358', 10000.00),
    ('35813/2026', 'Student13', 'Test358', 10000.00),
    ('35814/2026', 'Student14', 'Test358', 10000.00),
    ('35815/2026', 'Student15', 'Test358', 10000.00),
    ('35816/2026', 'Student16', 'Test358', 10000.00),
    ('35817/2026', 'Student17', 'Test358', 10000.00),
    ('35818/2026', 'Student18', 'Test358', 10000.00),
    ('35819/2026', 'Student19', 'Test358', 10000.00),
    ('35820/2026', 'Student20', 'Test358', 10000.00),
    ('35821/2026', 'Student21', 'Test358', 10000.00),
    ('35822/2026', 'Student22', 'Test358', 10000.00),
    ('35823/2026', 'Student23', 'Test358', 10000.00),
    ('35824/2026', 'Student24', 'Test358', 10000.00),
    ('35825/2026', 'Student25', 'Test358', 10000.00),
    ('35826/2026', 'Student26', 'Test358', 10000.00),
    ('35827/2026', 'Student27', 'Test358', 10000.00),
    ('35828/2026', 'Student28', 'Test358', 10000.00),
    ('35829/2026', 'Student29', 'Test358', 10000.00),
    ('35830/2026', 'Student30', 'Test358', 10000.00),
    ('35831/2026', 'Student31', 'Test358', 10000.00),
    ('35832/2026', 'Student32', 'Test358', 10000.00),
    ('35833/2026', 'Student33', 'Test358', 10000.00),
    ('35834/2026', 'Student34', 'Test358', 10000.00),
    ('35835/2026', 'Student35', 'Test358', 10000.00),
    ('35836/2026', 'Student36', 'Test358', 10000.00),
    ('35837/2026', 'Student37', 'Test358', 10000.00),
    ('35838/2026', 'Student38', 'Test358', 10000.00),
    ('35839/2026', 'Student39', 'Test358', 10000.00),
    ('35840/2026', 'Student40', 'Test358', 10000.00),
    ('35841/2026', 'Student41', 'Test358', 10000.00),
    ('35842/2026', 'Student42', 'Test358', 10000.00),
    ('35843/2026', 'Student43', 'Test358', 10000.00),
    ('35844/2026', 'Student44', 'Test358', 10000.00),
    ('35845/2026', 'Student45', 'Test358', 10000.00),
    ('35846/2026', 'Student46', 'Test358', 10000.00),
    ('35847/2026', 'Student47', 'Test358', 10000.00),
    ('35848/2026', 'Student48', 'Test358', 10000.00),
    ('35849/2026', 'Student49', 'Test358', 10000.00),
    ('35850/2026', 'Student50', 'Test358', 10000.00);