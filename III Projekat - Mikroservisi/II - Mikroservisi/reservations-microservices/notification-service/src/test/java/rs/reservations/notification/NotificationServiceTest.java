package rs.reservations.notification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class NotificationServiceTest {

    @Autowired
    NotificationService service;

    @Autowired
    NotificationRepository repository;

    @Autowired
    MockMvc mvc;

    private static ReservationStatusChangedEvent event(long reservationId, String status, String email) {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        return new ReservationStatusChangedEvent(
                reservationId, 2L, "Sala B", 1L, email, "Ana Petrović",
                null, status, start, start.plusHours(2), null,
                LocalDateTime.now(), "Prvi sprat");
    }

    @Test
    void sameEventTwice_createsOnlyOneNotification() {
        service.handle(event(100L, "PENDING", "ana.petrovic@firma.rs"));
        service.handle(event(100L, "PENDING", "ana.petrovic@firma.rs"));

        assertThat(repository.findByReservationIdOrderByIdAsc(100L)).hasSize(1);
    }

    @Test
    void differentStatusesOfSameReservation_createSeparateNotifications() {
        service.handle(event(101L, "PENDING", "ana.petrovic@firma.rs"));
        service.handle(event(101L, "APPROVED", "ana.petrovic@firma.rs"));

        assertThat(repository.findByReservationIdOrderByIdAsc(101L)).hasSize(2);
    }

    @Test
    void simulatedFailure_throwsSoThatRabbitRetries() {
        NotificationService failing = new NotificationService(mock(NotificationRepository.class),
                new NotificationProperties("marko", "EMAIL"));

        assertThatThrownBy(() -> failing.handle(event(102L, "PENDING", "marko.ilic@firma.rs")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Simulirana greška");
    }

    @Test
    void notifications_onlyForAdmin() throws Exception {
        mvc.perform(get("/api/v1/notifications").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/notifications").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }
}