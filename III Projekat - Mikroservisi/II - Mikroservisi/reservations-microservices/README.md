# Rezervacije – mikroservisi (faza 2)

Ista poslovna priča kao `reservation-system` (modularni monolit), podeljena na nezavisne servise.

| Servis | Port | Baza | Šta radi |
|---|---|---|---|
| gateway | 8080 | – | jedini ulaz; rutira zahteve, proverava da li token postoji i važi, dodaje X-Correlation-Id |
| user-service | 8081 | users_db | korisnici, prijava, **izdaje JWT** |
| catalog-service | 8082 | catalog_db | kategorije i resursi |
| reservation-service | 8083 | reservations_db | rezervacije; poziva catalog-service (REST + circuit breaker); događaje šalje preko outbox-a u RabbitMQ |
| notification-service | 8084 | notifications_db | sluša RabbitMQ, pravi obaveštenja (idempotentno, retry, DLQ) |
| platform-common | – | – | biblioteka: JWT provera, correlation id, greške, Swagger (nije servis) |

## Pokretanje

Tri načina, isti kod i isti `application.yml`:

| Varijanta | Šta radi gde | Kada |
|---|---|---|
| A – bez Docker-a | XAMPP MySQL + RabbitMQ na Windows-u, servisi iz IntelliJ-a | kad Docker nije dozvoljen ili instaliran |
| B – infrastruktura u Docker-u | MariaDB i RabbitMQ u Docker-u, servisi iz IntelliJ-a | **podrazumevano za razvoj i vežbe**: breakpoint-i, brz restart jednog servisa, logovi u IntelliJ-u |
| C – ceo sistem u Docker-u | svih sedam kontejnera, jednom komandom | demo i brza provera; najbliže OpenShift-u |

### Varijanta A – bez Docker-a (XAMPP + lokalni RabbitMQ)
1. XAMPP Control Panel → Start **MySQL**. RabbitMQ servis na Windows-u mora da radi (konzola http://localhost:15672).
2. phpMyAdmin → SQL → pokreni `db/create-databases.sql` (pravi 4 baze sa utf8mb4).
3. IntelliJ: otvori **root** `pom.xml` kao projekat (Open → izaberi folder) i sačekaj Maven.
4. Gore desno izaberi **Svi servisi** → ▶ (pokreće 5 aplikacija; svaka ima svoju karticu u Services/Run prozoru).

### Varijanta B – Docker Compose (samo infrastruktura)
1. Zaustavi XAMPP MySQL i RabbitMQ servis na Windows-u (portovi 3306, 5672, 15672).
2. `docker compose up -d` u folderu projekta – podiže MariaDB (sa 4 baze) i RabbitMQ.
3. U IntelliJ-u pokreni **Svi servisi** – podešavanja su ista, sve je na localhost-u.

### Varijanta C – ceo sistem u Docker-u (bez IntelliJ-a, bez ručnog pokretanja)
1. Zaustavi XAMPP MySQL, RabbitMQ servis na Windows-u i servise u IntelliJ-u (portovi 3306, 5672, 15672, 8080–8084).
2. Dupli klik na `docker-start.cmd` ili u folderu projekta:
   `docker compose --profile app up -d --build`
3. Prvo pokretanje traje duže: preuzimaju se image-i i Maven biblioteke, a kod se kompajlira unutar Docker-a
   (na računaru ne trebaju ni Maven ni JDK). Sledeća pokretanja su brza.
4. Isti `http/api-requests.http` radi bez izmena – gateway je i dalje na http://localhost:8080.
5. Zaustavljanje: `docker-stop.cmd` ili `docker compose --profile app down` (podaci baze ostaju).

Korisno:
- `docker compose --profile app ps` – šta radi
- `docker compose logs -f reservation-service` – log jednog servisa (Ctrl+C za izlaz)
- posle izmene koda ponovo `docker compose --profile app up -d --build` – ponovo se grade samo izmenjeni servisi

Kako to radi: `Dockerfile` u korenu pravi image za bilo koji servis (argument `SERVICE`).
U Docker-u servisi jedni druge vide po imenu (`mariadb`, `rabbitmq`, `catalog-service`…), zato
`docker-compose.yml` menja adrese promenljivama okruženja (`SPRING_DATASOURCE_URL`, `SPRING_RABBITMQ_HOST`,
`APP_CATALOG_BASE_URL`, `USER_SERVICE_URL`…) – `application.yml` i kod ostaju isti.

### Probaj
- **Postman** (radi svuda, besplatno): Import → `http/Rezervacije-mikroservisi.postman_collection.json`.
  Redom: tri prijave (tokeni se sami pamte), resursi, rezervacija, odobravanje, obaveštenja.
- **IntelliJ HTTP Client:** `http/api-requests.http` – isti pozivi; zelena strelica radi samo uz Ultimate pretplatu.
- **Swagger** svakog servisa: http://localhost:8081/swagger-ui.html … 8084 (dugme **Authorize** → nalepi token).
- **PowerShell:** `curl.exe -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{\"username\":\"ana\",\"password\":\"lozinka\"}'`

## IntelliJ IDEA: besplatna verzija i Ultimate

Od verzije 2025.3 postoji jedan IntelliJ IDEA: osnovni deo je besplatan (nekadašnji Community, uz dodatke),
a napredni alati traže Ultimate pretplatu. **Sve tri varijante pokretanja (A, B, C) rade u besplatnoj verziji.**

| Šta | Besplatna verzija | Ultimate pretplata |
|---|---|---|
| Otvaranje root `pom.xml`, build svih modula | da | da |
| Run konfiguracije iz `.run/` (*Application*, *Compound* „Svi servisi”, *Maven*) | da | da |
| Pokretanje testova | da | da |
| `http/api-requests.http` (zelena strelica) | **ne** → Postman kolekcija, Swagger ili `curl.exe` | da |
| Docker prozor u IDE-u (kontejneri, logovi) | plugin **Docker** se instalira ručno: Settings → Plugins → Marketplace | ugrađen |
| `docker compose …` iz terminala (varijante B i C) | da – ne zavisi od IDE-a | da |
| Spring anotacije, bean-ovi, Endpoints u Services prozoru | osnovno isticanje | potpuno |
| Database prozor (umesto phpMyAdmin-a) | osnovno: konekcija, tabele, SQL | potpuni alati za podatke |

Run konfiguracije su namerno tipa *Application* (glavna klasa svakog servisa), a ne *Spring Boot*, da bi
radile isto u obe verzije.

Korisnici (lozinka `lozinka`): `ana`, `marko` (USER), `jelena` (APPROVER), `admin` (ADMIN).

## Testovi
Run konfiguracija **Svi testovi (mvn test)** ili desni klik na projekat → Run 'All Tests'.
Testovi koriste H2 u memoriji; za njih ne trebaju ni MariaDB ni RabbitMQ ni ostali servisi.

## Važno
- `platform.jwt.secret` mora biti **isti** u svim servisima i gateway-u (ovde razvojna vrednost; u produkciji `JWT_SECRET`).
- Šemu baze pravi samo Flyway (`ddl-auto: none`). Između servisa nema stranih ključeva – samo ID-jevi.
