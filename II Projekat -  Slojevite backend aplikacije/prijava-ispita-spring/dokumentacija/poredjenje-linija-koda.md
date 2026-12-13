# Poređenje broja linija koda Dela A i Dela B

## 1. Cilj poređenja

Cilj poređenja je utvrđivanje uticaja Spring Boot i Spring Data JPA tehnologija na količinu izvornog koda u odnosu na implementaciju zasnovanu na JDBC i Jersey tehnologijama.

## 2. Metodologija

Brojanje linija koda izvršeno je programskom analizom izvornih Java datoteka oba projekta.

Primenjena su ista pravila za obe implementacije:

- Analizirane su Java datoteke iz direktorijuma src/main/java.
- Prazne linije i komentari nisu uračunati.
- Importi, anotacije, konstruktori, getteri i setteri su uračunati.
- Klijent za testiranje konkurentnosti nije uračunat.
- Testovi, SQL skripte, dokumentacija i konfiguracione datoteke koje nisu Java datoteke nisu uračunati.
- Specification je uračunat u sloj za pristup podacima.
- Pokretačke klase aplikacija uračunate su u konfiguracioni sloj.

## 3. Rezultati poređenja

| Sloj | Deo A | Deo B | Razlika | Promena |
|---|---:|---:|---:|---:|
| Model | 312 | 344 | +32 | +10,26% |
| Pristup podacima | 597 | 111 | -486 | -81,41% |
| Servisni sloj | 539 | 516 | -23 | -4,27% |
| REST sloj | 199 | 279 | +80 | +40,20% |
| DTO i mapper | 388 | 436 | +48 | +12,37% |
| Konfiguracija i obrada grešaka | 125 | 201 | +76 | +60,80% |
| Ukupno | 2160 | 1887 | -273 | -12,64% |

Broj analiziranih Java datoteka u Delu A iznosi 33, dok u Delu B iznosi 31.

## 4. Analiza rezultata

### Model

Broj linija koda povećan je zbog JPA anotacija i definisanja relacija između entiteta.

### Sloj za pristup podacima

Najveće smanjenje broja linija koda ostvareno je u sloju za pristup podacima, gde je broj linija smanjen sa 597 na 111.

Spring Data JPA omogućava korišćenje JpaRepository interfejsa, izvedenih metoda, JPQL upita i Specification mehanizma, čime se uklanja potreba za velikim delom ručno pisanog JDBC koda.

### Servisni sloj

Broj linija koda smanjen je sa 539 na 516. Smanjenje je ostvareno primenom deklarativnog upravljanja transakcijama, automatskog upravljanja konekcijama i Dirty Checking mehanizma.

Poslovna pravila ostala su očuvana u obe implementacije.

### REST sloj

Povećanje broja linija koda povezano je sa korišćenjem Spring MVC anotacija, validacijom zahteva i dokumentovanjem REST operacija pomoću OpenAPI anotacija.

### DTO i mapper

Povećanje broja linija koda povezano je sa Bean Validation anotacijama i mapiranjem JPA entiteta u odgovarajuće DTO objekte.

### Konfiguracija i obrada grešaka

Povećanje broja linija koda povezano je sa proširenom obradom izuzetaka, korišćenjem ProblemDetail objekata i OpenAPI konfiguracijom.

## 5. Zaključak

Implementacija Dela A sadrži 2160 linija koda, dok implementacija Dela B sadrži 1887 linija koda.

Ukupan broj linija koda smanjen je za 273 linije, odnosno 12,64%.

Najznačajnije smanjenje ostvareno je u sloju za pristup podacima i iznosi 81,41%.

Iako pojedini slojevi Dela B sadrže više linija koda zbog dodatnih anotacija, validacije, dokumentovanja i obrade izuzetaka, ukupna količina izvornog koda je smanjena.

Rezultati pokazuju da Spring Data JPA značajno smanjuje potrebu za ručnom implementacijom pristupa podacima.

Sam broj linija koda nije dovoljan pokazatelj kvaliteta, održivosti ili performansi aplikacije.