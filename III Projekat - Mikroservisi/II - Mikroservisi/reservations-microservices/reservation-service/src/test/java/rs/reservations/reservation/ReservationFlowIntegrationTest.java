package rs.reservations.reservation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.common.ServiceUnavailableException;
import rs.reservations.reservation.catalog.CatalogClient;
import rs.reservations.reservation.catalog.ResourceInfo;
import rs.reservations.reservation.events.OutboxEventRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ceo reservation-service, ali BEZ catalog-service-a: CatalogClient je zamenjen mock-om.
 * Tako testiramo i scenario "katalog ne radi" bez gašenja ičega.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ReservationFlowIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OutboxEventRepository outbox;

    @MockitoBean
    CatalogClient catalogClient;

    private static final LocalDateTime TOMORROW_10 = LocalDate.now().plusDays(1).atTime(10, 0);

    private static JwtRequestPostProcessor user(long id, String username, String role) {
        return jwt().jwt(j -> j.subject(username)
                        .claim("uid", id)
                        .claim("name", username)
                        .claim("email", username + "@firma.rs")
                        .claim("roles", List.of(role)))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private static JwtRequestPostProcessor ana() {
        return user(1L, "ana", "USER");
    }

    private static JwtRequestPostProcessor jelena() {
        return user(3L, "jelena", "APPROVER");
    }

    private static String body(long resourceId, LocalDateTime start, LocalDateTime end) {
        return "{\"resourceId\":" + resourceId + ",\"startTime\":\"" + start + "\",\"endTime\":\"" + end
                + "\",\"purpose\":\"Sastanak\"}";
    }

    private void catalogReturnsActive(long id, String name) {
        when(catalogClient.getResource(eq(id), any()))
                .thenReturn(new ResourceInfo(id, name, 6, true, 1L, "Sale", "Prvi sprat"));
    }

    @Test
    void create_returns201_andWritesEventToOutbox() throws Exception {
        catalogReturnsActive(2L, "Sala B");
        long before = outbox.count();

        mvc.perform(post("/api/v1/reservations").with(ana())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(2L, TOMORROW_10, TOMORROW_10.plusHours(2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.resourceName").value("Sala B"))
                .andExpect(jsonPath("$.resourceLocation").value("Prvi sprat"))
                .andExpect(jsonPath("$.username").value("ana"));

        assertThat(outbox.count()).isEqualTo(before + 1);
    }

    @Test
    void overlappingTerm_returns409() throws Exception {
        catalogReturnsActive(1L, "Sala A");
        mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(1L, TOMORROW_10, TOMORROW_10.plusHours(2))))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(1L, TOMORROW_10.plusHours(1), TOMORROW_10.plusHours(3))))
                .andExpect(status().isConflict());
    }

    @Test
    void adjacentTerm_10to12_and_12to14_doesNotOverlap() throws Exception {
        catalogReturnsActive(1L, "Sala A");
        mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(1L, TOMORROW_10, TOMORROW_10.plusHours(2))))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(1L, TOMORROW_10.plusHours(2), TOMORROW_10.plusHours(4))))
                .andExpect(status().isCreated());
    }

    @Test
    void catalogUnavailable_returns503() throws Exception {
        when(catalogClient.getResource(eq(3L), any()))
                .thenThrow(new ServiceUnavailableException("Katalog trenutno nije dostupan"));

        mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(3L, TOMORROW_10, TOMORROW_10.plusHours(1))))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void inactiveResource_returns409() throws Exception {
        when(catalogClient.getResource(eq(5L), any()))
                .thenReturn(new ResourceInfo(5L, "Projektor Epson", null, false, 3L, "Oprema", "Prvi sprat"));

        mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(5L, TOMORROW_10, TOMORROW_10.plusHours(1))))
                .andExpect(status().isConflict());
    }

    @Test
    void approver_canApprove_user_cannot() throws Exception {
        catalogReturnsActive(4L, "Kombi");
        String response = mvc.perform(post("/api/v1/reservations").with(ana()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(4L, TOMORROW_10, TOMORROW_10.plusHours(1))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mvc.perform(post("/api/v1/reservations/" + id + "/approve").with(ana()))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/reservations/" + id + "/approve").with(jelena()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.decidedBy").value("jelena"));
    }

    @Test
    void withoutToken_returns401() throws Exception {
        mvc.perform(get("/api/v1/reservations/my")).andExpect(status().isUnauthorized());
    }
}