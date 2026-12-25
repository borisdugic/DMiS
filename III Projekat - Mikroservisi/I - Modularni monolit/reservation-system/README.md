# Reservation System – faza 1: modularni monolit

Rezervacija resursa (sale, vozila, oprema) sa odobravanjem, obaveštenjima i RabbitMQ-om.
Nastavak na projekat *resource-management*; priprema za mikroservise (faza 2).

**Tehnologije:** Java 21 · Spring Boot 3.5 · JPA/Hibernate · **Flyway** · **Spring Security** · **RabbitMQ** ·
MapStruct · Spring Cache · Actuator · MariaDB (XAMPP) · JUnit 5 + Mockito + H2 · Spring Modulith (provera modula)

## Pokretanje

1. **XAMPP:** pokreni MySQL (i Apache za phpMyAdmin).
2. **phpMyAdmin → New:** napravi bazu `reservations`, collation **utf8mb4_unicode_ci**
   (zbog č, ć, ž, š, đ u podacima).
3. **IntelliJ:** File → Open → folder `reservation-system`, SDK 21+.
4. Pokreni **ReservationsApplication [lokalni događaji]**.
   Flyway pri prvom startu napravi tabele i ubaci početne podatke (vidi tabelu `flyway_schema_history`).
5. Swagger: http://localhost:8080/swagger-ui.html → dugme **Authorize**.

| Korisnik | Uloga | Lozinka |
|---|---|---|
| ana, marko | USER | lozinka |
| jelena | APPROVER | lozinka |
| admin | ADMIN | lozinka |

### Sa RabbitMQ-om (profil `rabbit`)

1. Instaliraj **Erlang/OTP**, pa **RabbitMQ** za Windows (verzije moraju da se slažu – tabela
   „Erlang Version Requirements” na rabbitmq.com). Potrebna su admin prava.
2. RabbitMQ radi kao Windows servis (port 5672). Uključi web konzolu, u *RabbitMQ Command Prompt (sbin dir)*:
   `rabbitmq-plugins enable rabbitmq_management` → http://localhost:15672 (guest / guest).
3. Pokreni **ReservationsApplication [RabbitMQ]** (`-Dspring.profiles.active=rabbit`).
4. U konzoli: Exchanges → `reservations.events`, Queues → `notifications.reservation-events` i `...dlq`.

Ako RabbitMQ ne može da se instalira, aplikacija radi i bez njega (bez profila `rabbit`).

## Moduli

```
rs.reservations
├── shared        BaseEntity (auditing), greške, correlation id, keš, async, Clock
├── user          UserApi (javno) · internal: korisnici, Spring Security
├── catalog       CatalogApi (javno) · internal: kategorije, resursi, pretraga, ETag
├── reservation   ReservationStatus, ReservationStatusChangedEvent (javno)
│                 internal: rezervacije, pravila, zakazani posao, slanje u RabbitMQ
└── notification  internal: obaveštenja – lokalni slušalac ILI RabbitMQ slušalac
```

Pravilo: modul sme da koristi samo **javne klase u korenu** drugog modula, nikad `.internal`.
To proverava `ModularityTest`.

## Šta je novo u odnosu na prvi projekat

| Sloj | Novo |
|---|---|
| Baza | Flyway migracije (`db/migration/V1…V5`), Hibernate `ddl-auto: none`, auditing (ko/kada), soft delete |
| Repository | `Specification` (dinamička pretraga), projekcija `ReservationSlot`, `@Lock(PESSIMISTIC_WRITE)`, JPQL za preklapanje termina |
| Service | mašina stanja, domenski događaji, `@TransactionalEventListener(AFTER_COMMIT)`, `@Async`, `@Scheduled`, `@Cacheable`, MapStruct, `@ConfigurationProperties`, `Clock` |
| API | `/api/v1`, ETag + If-Match (412), ProblemDetail |
| Bezbednost | Spring Security, BCrypt, uloge, `@PreAuthorize` |
| Poruke | RabbitMQ: topic exchange, red, retry, dead letter red, idempotentan potrošač, correlation id |
| Nadzor | Actuator (`/actuator/health`, metrics, caches), correlation id u logu |
| Testovi | unit (čist + Mockito), `@DataJpaTest`, integracioni sa MockMvc + bezbednošću, Awaitility, Spring Modulith |

## Testovi

Desni klik na `src/test/java` → *Run 'All Tests'* (ili run konfiguracija **Svi testovi**).
Testovi koriste H2 bazu i **iste Flyway migracije**; ne trebaju im ni XAMPP ni RabbitMQ.

## Vežbe

1. **Nova migracija:** dodaj `V6__resource_floor.sql` (kolona `floor INT`), polje u `Resource` i DTO-u.
2. **Granice modula:** u `ReservationService` ubaci `ResourceRepository` iz `catalog.internal` → pokreni `ModularityTest`.
3. **Retry i DLQ:** `app.notification.simulate-failure-for: marko`, profil `rabbit`, marko napravi rezervaciju →
   prati 3 pokušaja u logu i poruku u `…dlq` redu.
4. **Keš:** uključi `org.hibernate.SQL: DEBUG`, dvaput pozovi `/api/v1/resources/1/occupied` i uporedi SQL u logu.
