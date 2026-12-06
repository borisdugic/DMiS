# Poredjenje rezultata testova konkurentnosti

## 1. Uslovi testiranja

Testiranje je izvrseno nad tri implementacije prijave ispita:

- Implementacija bez zastite od konkurentnosti.
- Implementacija sa pesimistickim zakljucavanjem.
- Implementacija sa optimistickim zakljucavanjem.

Za sva tri testa koriscen je isti klijent implementiran pomocu ExecutorService i CountDownLatch.

Broj konkurentnih zahteva iznosio je 50, dok je kapacitet ispita iznosio 28 mesta. Svaki zahtev odnosio se na razlicitog studenta koji pokusava da prijavi isti ispit.

Pocetno stanje racuna svakog testnog studenta iznosilo je 10000 RSD, dok je naknada za prijavu ispita iznosila 1300 RSD.

Pre svakog validnog testiranja baza je vracena u pocetno stanje.

## 2. Rezultati testiranja

| Parametar | Bez zastite | Pesimisticko | Optimisticko |
|---|---:|---:|---:|
| Broj zahteva | 50 | 50 | 50 |
| Uspesne prijave (201) | 30 | 28 | 1 |
| Konflikti (409) | 20 | 22 | 49 |
| Ostale greske | 0 | 0 | 0 |
| Broj prijava u bazi | 30 | 28 | 1 |
| Prekoracenje kapaciteta | 2 | 0 | 0 |
| Negativni racuni | 0 | 0 | 0 |
| Ukupna naplata (RSD) | 39000 | 36400 | 1300 |
| Trajanje testa (ms) | 204 | 242 | 583 |

## 3. Implementacija bez zastite

Kod implementacije bez zastite vise transakcija moze istovremeno procitati isti broj prijavljenih studenata i utvrditi da postoje slobodna mesta.

U testu je evidentirano 30 prijava, iako je kapacitet ispita iznosio 28 mesta. Time je naruseno poslovno pravilo o maksimalnom kapacitetu ispita.

Iako je ova implementacija imala najkrace izmereno vreme izvrsavanja, ona nije prihvatljiva zbog narusavanja integriteta podataka.

## 4. Pesimisticko zakljucavanje

Pesimisticko zakljucavanje implementirano je pomocu SQL naredbe SELECT FOR UPDATE.

Redovi studenta i ispita zakljucavaju se pre izvrsavanja poslovnih provera. Zakljucavanja se oslobadjaju nakon izvrsavanja commit ili rollback operacije.

Od ukupno 50 zahteva, 28 je uspesno izvrseno, dok su 22 zahteva odbijena zbog popunjenog kapaciteta.

Prednost ovog pristupa je sprecavanje konkurentnih izmena istog resursa tokom izvrsavanja poslovne operacije.

Nedostatak je cekanje drugih transakcija na oslobadjanje zakljucanih redova, kao i mogucnost nastanka deadlock situacija.

## 5. Optimisticko zakljucavanje

Optimisticko zakljucavanje implementirano je pomocu kolone version u tabelama student i ispit.

Prilikom azuriranja podataka proverava se da li je verzija reda jednaka prethodno procitanoj verziji. Ukoliko verzija nije promenjena, azuriranje se izvrsava i verzija se povecava za jedan.

Ukoliko je verzija promenjena, transakcija se ponistava i korisniku se vraca HTTP status 409.

U testu je evidentirana jedna uspesna prijava, dok je 49 zahteva odbijeno zbog promene verzije ispita.

Kapacitet nije prekoracen, a naplata naknade kod neuspesnih zahteva ponistena je pomocu rollback operacije.

Prednost ovog pristupa je odsustvo eksplicitnog zakljucavanja redova prilikom citanja podataka.

Nedostatak je veliki broj konflikata pri visokoj konkurentnosti nad istim resursom.

Automatsko ponavljanje neuspesnih transakcija nije implementirano. Korisnik nakon dobijanja statusa 409 moze ponovo poslati zahtev.


## 6. Zakljucak

Oba mehanizma zakljucavanja uspesno su sprecila prekoracenje kapaciteta ispita u sprovedenim testovima.

Za testirani scenario sa velikim brojem istovremenih zahteva nad istim ispitom, pesimisticko zakljucavanje pokazalo se kao pogodnije resenje, jer je omogucilo popunjavanje celokupnog kapaciteta uz manje konflikata.

Optimisticko zakljucavanje moze biti pogodnije u sistemima sa manjom ucestaloscu konkurentnih izmena istog resursa.

Testiranjem je potvrdjena ispravnost naplate naknada za evidentirane prijave. Testovi nisu obuhvatili istovremene prijave vise ispita od strane istog studenta, pa zastita stanja racuna u tom scenariju nije eksperimentalno potvrdjena.

Sve tri implementacije dostupne su kroz Git istoriju projekta, dok se detaljni rezultati testiranja nalaze u direktorijumu logovi.