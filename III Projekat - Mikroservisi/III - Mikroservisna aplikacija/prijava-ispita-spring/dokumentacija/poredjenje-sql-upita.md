# Poređenje SQL upita Dela A i Dela B

## 1. Cilj poređenja

Cilj je poređenje ručno pisanih JDBC SQL upita iz Dela A sa automatski generisanim Hibernate SQL upitima iz Dela B.

Analizirane su četiri operacije:

- Pronalaženje studenta prema ID-u.
- Filtriranje i straničenje ispita.
- Prikaz liste prijavljenih studenata.
- Prijava ispita i naplata naknade.

Broj upita Dela A utvrđen je analizom izvornog koda, dok je broj upita Dela B utvrđen na osnovu Hibernate SQL logova prikupljenih 13.12.2026. godine.

## 2. Pronalaženje studenta

Deo A koristi ručno napisan SQL upit:

```sql
SELECT * FROM student WHERE id = ?
```

Deo B koristi metodu `findById()`, na osnovu koje Hibernate generiše:

```sql
SELECT s1_0.id,
       s1_0.broj_indeksa,
       s1_0.ime,
       s1_0.prezime,
       s1_0.stanje_racuna,
       s1_0.version
FROM student s1_0
WHERE s1_0.id = ?
```

Obe implementacije izvršavaju jedan parametrizovani SELECT upit. Hibernate automatski određuje kolone na osnovu mapiranja entiteta.

## 3. Filtriranje i straničenje ispita

Deo A izvršava dva SQL upita:

```sql
SELECT * FROM ispitni_rok WHERE id = ?
```

```sql
SELECT * FROM ispit
WHERE ispitni_rok_id = ?
ORDER BY id
LIMIT ? OFFSET ?
```

Deo B koristi Specification i Pageable. Pored provere postojanja ispitnog roka, Hibernate generiše sledeće upite:

```sql
SELECT i1_0.id,
       i1_0.datum_vreme,
       i1_0.ispitni_rok_id,
       i1_0.nastavnik,
       i1_0.naziv,
       i1_0.version
FROM ispit i1_0
WHERE i1_0.ispitni_rok_id = ?
ORDER BY i1_0.id
LIMIT ?, ?
```

```sql
SELECT COUNT(i1_0.id)
FROM ispit i1_0
WHERE i1_0.ispitni_rok_id = ?
```

Deo B u posmatranom izvršavanju generiše jedan dodatni COUNT upit za određivanje ukupnog broja rezultata potrebnog za Page objekat.

## 4. Lista prijavljenih studenata

Deo A nakon provere postojanja ispita izvršava sledeći SQL upit:

```sql
SELECT s.broj_indeksa,
       s.ime,
       s.prezime,
       p.datum_prijave,
       sa.naziv AS naziv_sale
FROM prijava_ispita p
JOIN student s ON p.student_id = s.id
LEFT JOIN sala sa ON p.sala_id = sa.id
WHERE p.ispit_id = ?
ORDER BY s.prezime, s.ime, s.broj_indeksa
```

Deo B koristi JPQL upit sa JOIN FETCH:

```sql
SELECT p FROM PrijavaIspita p
JOIN FETCH p.student s
LEFT JOIN FETCH p.sala
WHERE p.ispit.id = :ispitId
ORDER BY s.prezime, s.ime, s.brojIndeksa
```

Hibernate na osnovu JPQL upita generiše SQL koji povezuje tabele prijava_ispita, student i sala.

Obe implementacije izvršavaju dva SQL upita, uključujući proveru postojanja ispita.

Deo A učitava samo potrebne kolone, dok Deo B učitava podatke potrebne za formiranje entiteta. Primenom JOIN FETCH izbegnut je N+1 problem pri učitavanju studenata i sala.

## 5. Prijava ispita i naplata naknade

Obe implementacije koriste optimističko zaključavanje.

| Redni broj | Deo A | Deo B |
|---|---|---|
| 1 | SELECT student | SELECT student |
| 2 | SELECT ispit | SELECT ispit |
| 3 | SELECT ispitni_rok | SELECT ispitni_rok |
| 4 | SELECT prijava_ispita | SELECT prijava_ispita |
| 5 | COUNT prijava u roku | COUNT prijava u roku |
| 6 | SELECT sale | SELECT sale |
| 7 | COUNT prijava ispita | COUNT prijava ispita |
| 8 | UPDATE student | UPDATE ispit |
| 9 | UPDATE ispit | INSERT prijava_ispita |
| 10 | INSERT prijava_ispita | UPDATE student |

U Delu A ažuriranje stanja računa izvršava se ručno napisanim SQL upitom:

```sql
UPDATE student
SET stanje_racuna = ?,
    version = version + 1
WHERE id = ? AND version = ?
```

U Delu B Hibernate automatski generiše SQL upit:

```sql
UPDATE student
SET broj_indeksa = ?,
    ime = ?,
    prezime = ?,
    stanje_racuna = ?,
    version = ?
WHERE id = ? AND version = ?
```

Deo B koristi Dirty Checking za automatsko evidentiranje promena entiteta.

Obe implementacije proveravaju verziju zapisa, čime se sprečava ažuriranje na osnovu zastarelih podataka.

U Delu A transakcijama se upravlja ručno, korišćenjem metoda setAutoCommit(false), commit() i rollback(), dok Deo B koristi anotaciju @Transactional.
