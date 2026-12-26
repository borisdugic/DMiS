# Testiranje konkurentnosti mikroservisne aplikacije

## 1. Cilj testiranja

Cilj testiranja je provera ponašanja mikroservisne aplikacije pri konkurentnom izvršavanju zahteva za prijavu ispita, kao i provera očuvanja konzistentnosti podataka između mikroservisa.

Posebna pažnja posvećena je sprečavanju prekoračenja kapaciteta ispita, dvostrukih prijava i nepravilne naplate naknade sa studentskih računa.

## 2. Uslovi testiranja

Testiranje je izvršeno 26.12.2026. godine pod sledećim uslovima:

- Broj konkurentnih zahteva: 50.
- Kapacitet ispita: 28.
- Početni broj prijava: 0.
- Početno stanje računa testnih studenata: 10000,00 RSD.
- Naknada za prijavu ispita: 1300,00 RSD.
- ID ispita: 1.
- ID studenata: od 7 do 56.
- Mehanizam zaštite: pesimističko zaključavanje.

Za testiranje je korišćena klasa `KlijentOpterecenja`, koja omogućava istovremeno pokretanje 50 zahteva korišćenjem klasa `ExecutorService` i `CountDownLatch`.

Svi zahtevi poslati su preko API Gateway-a na sledeću adresu:

```http
POST http://localhost:8080/api/prijave
```

Primer tela zahteva:

```json
{
  "studentId": 7,
  "ispitId": 1
}
```

Pre pokretanja testa provereno je da ne postoje prethodne prijave za izabrani ispit i da svi testni studenti imaju dovoljno sredstava za prijavu.

## 3. Rezultati HTTP zahteva

| Parametar | Očekivani rezultat | Ostvareni rezultat |
|---|---:|---:|
| Ukupan broj zahteva | 50 | 50 |
| Uspešne prijave (HTTP 201) | 28 | 28 |
| Popunjen kapacitet (HTTP 409) | 22 | 22 |
| Ostali konflikti (HTTP 409) | 0 | 0 |
| Nedostupni mikroservisi (HTTP 503) | 0 | 0 |
| Ostale greške | 0 | 0 |
| Trajanje testa | - | 1158 ms |

Svih 50 zahteva imalo je različite vrednosti zaglavlja `X-Correlation-Id`, čime je omogućeno praćenje pojedinačnih zahteva kroz mikroservise.

Kompletan ispis izvršavanja testa nalazi se u fajlu:

[Log testiranja konkurentnosti](../logovi/K18-konkurentnost-mikroservisi.txt)

## 4. Provera stanja baza podataka

Nakon izvršavanja testa izvršena je provera podataka u bazama `registration_358` i `student_358`.

### 4.1. Provera ukupnog broja prijava

```sql
SELECT COUNT(*) AS broj_prijava
FROM registration_358.prijava_ispita
WHERE ispit_id = 1;
```

Rezultat:

| broj_prijava |
|---:|
| 28 |

Broj evidentiranih prijava odgovara maksimalnom kapacitetu ispita.

### 4.2. Provera dvostrukih prijava

```sql
SELECT student_id, COUNT(*) AS broj_prijava
FROM registration_358.prijava_ispita
WHERE ispit_id = 1
GROUP BY student_id
HAVING COUNT(*) > 1;
```

Rezultat: 0 redova.

Nijedan student nije prijavljen više puta za isti ispit.

### 4.3. Provera stanja računa studenata

```sql
SELECT stanje_racuna, COUNT(*) AS broj_studenata
FROM student_358.student
WHERE id BETWEEN 7 AND 56
GROUP BY stanje_racuna;
```

Rezultat:

| Stanje računa (RSD) | Broj studenata |
|---|---:|
| 8700,00 | 28 |
| 10000,00 | 22 |

Nakon izvršavanja testa evidentirano je 28 studenata sa umanjenim stanjem računa za iznos naknade i 22 studenta sa nepromenjenim stanjem računa.

Nije evidentirano nijedno negativno stanje računa među testnim studentima.

### 4.4. Provera ukupnog iznosa naplaćenih naknada

```sql
SELECT SUM(iznos) AS ukupno_naplaceno
FROM student_358.zaduzenje
WHERE student_id BETWEEN 7 AND 56
AND ispit_id = 1
AND novac_vracen = 0;
```

Rezultat:

| ukupno_naplaceno |
|---:|
| 36400,00 |

Očekivani iznos naplaćenih naknada:

28 × 1300,00 = 36400,00 RSD

Ukupan iznos evidentiranih zaduženja odgovara očekivanom iznosu naplaćenih naknada.

## 5. Provera konzistentnosti podataka

| Parametar | Rezultat |
|---|---:|
| Kapacitet ispita | 28 |
| Broj evidentiranih prijava | 28 |
| Prekoračenje kapaciteta | 0 |
| Dvostruke prijave | 0 |
| Negativna stanja računa | 0 |
| Broj studenata sa umanjenim stanjem računa | 28 |
| Broj studenata sa nepromenjenim stanjem računa | 22 |
| Očekivani iznos naknada (RSD) | 36400,00 |
| Naplaćeni iznos naknada (RSD) | 36400,00 |
| Razlika (RSD) | 0,00 |

## 6. Mehanizam zaštite od konkurentnog pristupa

U okviru mikroservisa `registration-service` implementirano je pesimističko zaključavanje korišćenjem pomoćne tabele `zakljucavanje_resursa` i SQL naredbe `SELECT FOR UPDATE`.

Zaključavanje se primenjuje nad resursima studenta i ispita, čime se kontroliše konkurentni pristup tokom izvršavanja poslovnih pravila prijave.

U okviru mikroservisa `student-service` primenjuje se pesimističko zaključavanje studentskog računa prilikom naplate naknade.

Za povezivanje prijave ispita i odgovarajućeg zaduženja koristi se jedinstveni identifikator operacije `operacija_id`.

## 7. Zaključak

Prilikom izvršavanja 50 istovremenih zahteva uspešno je realizovano 28 prijava, dok su preostala 22 zahteva odbijena zbog popunjenog kapaciteta ispita.

Proverom baza podataka utvrđeno je da:

- Nije došlo do prekoračenja kapaciteta ispita.
- Nisu evidentirane dvostruke prijave.
- Nisu evidentirana negativna stanja računa.
- Ukupan iznos naplaćenih naknada odgovara broju uspešnih prijava.
- Nisu zabeležene neočekivane HTTP greške.
- Svi zahtevi imaju jedinstvene korelacione identifikatore.

Ukupno trajanje testa iznosilo je 1158 ms.

Dobijeni rezultati potvrđuju očuvanje proverenih pravila konzistentnosti podataka u posmatranom testu konkurentnog pristupa mikroservisnoj aplikaciji.