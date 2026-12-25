package rs.reservations.reservation;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import rs.reservations.notification.internal.Notification;
import rs.reservations.notification.internal.NotificationRepository;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integracioni test "od HTTP zahteva do baze": cela aplikacija, prava bezbednost
 * (HTTP Basic, lozinke iz Flyway seed-a), H2 baza, domenski događaji i obaveštenja.
 *
 * Klasa NIJE @Transactional: događaji se obrađuju tek POSLE commit-a (AFTER_COMMIT),
 * a test sa rollback-om nikad ne bi stigao do commit-a. Zato svaki test koristi
 * drugi resurs, da se međusobno ne ometaju.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationFlowIntegrationTest {

    static final String PASS = "lozinka";
    static final LocalDateTime DAY = LocalDateTime.now().plusDays(5).withHour(10).withMinute(0).withSecond(0).withNano(0);

    @Autowired MockMvc mvc;
    @Autowired NotificationRepository notifications;

    @Test
    void withoutLogin_returns401() throws Exception {
        mvc.perform(get("/api/v1/reservations/my")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPassword_returns401() throws Exception {
        mvc.perform(get("/api/v1/reservations/my").with(httpBasic("ana", "pogresna")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createAndApprove_sendsTwoNotifications() throws Exception {
        long id = create("ana", 1, DAY, DAY.plusHours(2));

        mvc.perform(post("/api/v1/reservations/{id}/approve", id).with(httpBasic("jelena", PASS))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"note\":\"Odobreno\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.decidedBy").value("jelena"));

        // Obaveštenja se šalju asinhrono → čekamo do 5 sekundi da se pojave.
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(notifications.findByReservationIdOrderByIdAsc(id))
                        .extracting(Notification::getReservationStatus)
                        .containsExactlyInAnyOrder("PENDING", "APPROVED"));
    }

    @Test
    void userCannotApprove_returns403() throws Exception {
        long id = create("ana", 2, DAY, DAY.plusHours(1));

        mvc.perform(post("/api/v1/reservations/{id}/approve", id).with(httpBasic("marko", PASS)))
                .andExpect(status().isForbidden());
    }

    @Test
    void overlappingTerm_returns409() throws Exception {
        create("marko", 3, DAY, DAY.plusHours(2));

        mvc.perform(post("/api/v1/reservations").with(httpBasic("ana", PASS))
                        .contentType(MediaType.APPLICATION_JSON).content(body(3, DAY.plusHours(1), DAY.plusHours(3))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("već rezervisan")));
    }

    @Test
    void approverCannotApproveOwnReservation_returns409() throws Exception {
        long id = create("jelena", 4, DAY, DAY.plusHours(1));

        mvc.perform(post("/api/v1/reservations/{id}/approve", id).with(httpBasic("jelena", PASS)))
                .andExpect(status().isConflict());
    }

    @Test
    void missingResource_returns400WithFieldError() throws Exception {
        mvc.perform(post("/api/v1/reservations").with(httpBasic("ana", PASS))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startTime\":\"" + DAY + "\",\"endTime\":\"" + DAY.plusHours(1) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.resourceId").exists());
    }

    // ---------------------------------------------------------------- pomoćne

    private long create(String user, long resourceId, LocalDateTime start, LocalDateTime end) throws Exception {
        String json = mvc.perform(post("/api/v1/reservations").with(httpBasic(user, PASS))
                        .contentType(MediaType.APPLICATION_JSON).content(body(resourceId, start, end)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private String body(long resourceId, LocalDateTime start, LocalDateTime end) {
        return "{\"resourceId\":" + resourceId + ",\"startTime\":\"" + start + "\",\"endTime\":\"" + end
                + "\",\"purpose\":\"Test\"}";
    }
}
