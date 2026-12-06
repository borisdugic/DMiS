# Logovi testiranja konkurentnosti

Testiranje je izvrseno pomocu klase KlijentOpterecenja, koja koristi ExecutorService i CountDownLatch.

Sva tri testa obuhvataju 50 konkurentnih zahteva za prijavu istog ispita sa kapacitetom od 28 mesta.

## Datoteke sa rezultatima

- [A35-bez-zastite.txt](A35-bez-zastite.txt) - testiranje bez zastite od konkurentnosti.
- [A37-pesimisticko.txt](A37-pesimisticko.txt) - testiranje pesimistickog zakljucavanja.
- [A39-optimisticko.txt](A39-optimisticko.txt) - testiranje optimistickog zakljucavanja.

## Pregled rezultata

| Implementacija | Uspesni zahtevi | Konflikti | Trajanje |
|---|---:|---:|---:|
| Bez zastite | 30 | 20 | 204 ms |
| Pesimisticko zakljucavanje | 28 | 22 | 242 ms |
| Optimisticko zakljucavanje | 1 | 49 | 583 ms |

Detaljna analiza rezultata nalazi se u datoteci [poredjenje-konkurentnosti.md](../dokumentacija/poredjenje-konkurentnosti.md).

Sve tri verzije implementacije dostupne su kroz Git istoriju projekta.