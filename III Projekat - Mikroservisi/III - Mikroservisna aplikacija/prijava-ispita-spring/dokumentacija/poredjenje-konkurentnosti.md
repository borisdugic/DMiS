# Poređenje rezultata konkurentnosti Dela A i Dela B

## 1. Cilj testiranja

Cilj testiranja je poređenje ponašanja JDBC i Spring Data JPA implementacija pri konkurentnom izvršavanju zahteva za prijavu ispita, kao i provera očuvanja konzistentnosti podataka.

## 2. Uslovi testiranja

Za svih pet testova korišćeni su isti osnovni uslovi:

- Broj konkurentnih zahteva: 50.
- Kapacitet ispita: 28.
- Početni broj prijava: 0.
- Početno stanje računa svakog testnog studenta: 10000,00 RSD.
- Naknada za prijavu ispita: 1300,00 RSD.
- ID ispita: 1.
- Isti klijent za testiranje konkurentnosti.

Pre svakog uporedivog testa vraćeno je početno stanje podataka.

## 3. Rezultati HTTP zahteva

| Implementacija | HTTP 201 | HTTP 409 | Ostale greške | Trajanje |
|---|---:|---:|---:|---:|
| Deo A – Bez zaštite | 30 | 20 | 0 | 204 ms |
| Deo A – Pesimističko zaključavanje | 28 | 22 | 0 | 242 ms |
| Deo A – Optimističko zaključavanje | 1 | 49 | 0 | 583 ms |
| Deo B – Pesimističko zaključavanje | 28 | 22 | 0 | 1105 ms |
| Deo B – Optimističko zaključavanje | 6 | 44 | 0 | 530 ms |

## 4. Provera stanja baze podataka

| Implementacija | Broj prijava | Naplaćene naknade (RSD) | Negativni računi | Prekoračenje kapaciteta |
|---|---:|---:|---:|---:|
| A – Bez zaštite | 30 | 39000,00 | 0 | 2 |
| A – Pesimističko | 28 | 36400,00 | 0 | 0 |
| A – Optimističko | 1 | 1300,00 | 0 | 0 |
| B – Pesimističko | 28 | 36400,00 | 0 | 0 |
| B – Optimističko | 6 | 7800,00 | 0 | 0 |

U svim posmatranim testovima ukupan iznos naplaćen sa računa odgovara ukupnom iznosu evidentiranih naknada.

## 5. Implementacija bez zaštite

U Delu A bez odgovarajućeg mehanizma zaključavanja uspešno je izvršeno 30 prijava, iako kapacitet ispita iznosi 28 mesta.

Kapacitet ispita prekoračen je za dva mesta, čime je potvrđeno da samo korišćenje transakcija nije dovoljno za očuvanje svih poslovnih pravila pri konkurentnom izvršavanju zahteva.

## 6. Pesimističko zaključavanje

U Delu A pesimističko zaključavanje implementirano je korišćenjem SQL naredbe SELECT FOR UPDATE.

U Delu B korišćena je anotacija @Lock sa režimom PESSIMISTIC_WRITE.

Obe implementacije ostvarile su identičan broj uspešnih prijava i konflikata:

- 28 uspešnih prijava.
- 22 konflikta.
- Bez prekoračenja kapaciteta.
- Bez negativnih stanja računa.
- Bez neočekivanih HTTP grešaka.

Trajanje testa u Delu A iznosilo je 242 ms, dok je u Delu B iznosilo 1105 ms.

U konkretnom izvršavanju trajanje testa Dela B bilo je veće za 356,61%.

## 7. Optimističko zaključavanje

U Delu A optimističko zaključavanje implementirano je ručno napisanim SQL UPDATE upitima koji proveravaju prethodnu verziju zapisa.

U Delu B korišćena je anotacija @Version, uz uslovni JPQL UPDATE upit za povećavanje verzije ispita.

| Parametar | Deo A | Deo B |
|---|---:|---:|
| Uspešne prijave | 1 | 6 |
| Konflikti | 49 | 44 |
| Završna verzija ispita | 1 | 6 |
| Broj studenata sa verzijom 1 | 1 | 6 |
| Broj studenata sa verzijom 0