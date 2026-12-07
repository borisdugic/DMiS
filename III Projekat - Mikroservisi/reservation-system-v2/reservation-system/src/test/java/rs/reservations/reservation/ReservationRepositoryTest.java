package rs.reservations.reservation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import rs.reservations.catalog.CatalogApi.ResourceSummary;
import rs.reservations.reservation.internal.Reservation;
import rs.reservations.reservation.internal.ReservationRepository;
import rs.reservations.shared.AuditingConfig;
import rs.reservations.user.UserApi.Role;
import rs.reservations.user.UserApi.UserSummary;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @DataJpaTest: podiže samo JPA sloj (repozitorijume + H2 + Flyway), bez web-a i servisa.
 * Proveravamo da JPQL upit za preklapanje termina radi tačno i na granicama.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(AuditingConfig.class)
class ReservationRepositoryTest {

    static final ResourceSummary SALA = new ResourceSummary(1L, "Sala A", "SALA-A", null, 20, "Sale");
    static final UserSummary ANA = new UserSummary(1L, "ana", "Ana", "ana@firma.rs", Role.USER);
    static final LocalDateTime T10 = LocalDateTime.of(2030, 1, 15, 10, 0);
    static final LocalDateTime T12 = T10.plusHours(2);

    @Autowired ReservationRepository repository;

    @Test
    void overlapDetection_respectsBoundaries() {
        repository.save(Reservation.create(SALA, ANA, T10, T12, null));   // 10:00 – 12:00

        assertThat(overlaps(T10.plusHours(1), T12.plusHours(1))).as("11–13").isTrue();
        assertThat(overlaps(T10.minusHours(1), T10.plusMinutes(1))).as("9–10:01").isTrue();
        assertThat(overlaps(T12, T12.plusHours(2))).as("12–14 se nadovezuje").isFalse();
        assertThat(overlaps(T10.minusHours(2), T10)).as("8–10 se nadovezuje").isFalse();
    }

    @Test
    void cancelledReservationDoesNotBlockTheTerm() {
        Reservation r = Reservation.create(SALA, ANA, T10, T12, null);
        r.transitionTo(ReservationStatus.CANCELLED);
        repository.save(r);

        assertThat(overlaps(T10, T12)).isFalse();
    }

    @Test
    void auditingFillsCreatedFields() {
        Reservation saved = repository.saveAndFlush(Reservation.create(SALA, ANA, T10, T12, null));

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");   // u testu nema prijavljenog korisnika
    }

    private boolean overlaps(LocalDateTime start, LocalDateTime end) {
        return repository.existsOverlapping(1L, start, end, ReservationStatus.BLOCKING);
    }
}
