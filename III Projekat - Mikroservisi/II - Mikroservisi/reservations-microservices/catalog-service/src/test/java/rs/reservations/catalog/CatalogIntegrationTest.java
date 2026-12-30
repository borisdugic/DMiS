package rs.reservations.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * jwt() pravi "lažni" ispravan token za test – user-service nam ovde ne treba.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CatalogIntegrationTest {

    @Autowired
    MockMvc mvc;

    private static final String NEW_RESOURCE = """
            {"name":"Sala C","inventoryCode":"SALA-C","location":"Drugi sprat","capacity":10,"categoryId":1}
            """;

    @Test
    void listResources_asUser_returnsSeededResources() throws Exception {
        mvc.perform(get("/api/v1/resources").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void getUnknownResource_returns404() throws Exception {
        mvc.perform(get("/api/v1/resources/999").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void withoutToken_returns401() throws Exception {
        mvc.perform(get("/api/v1/resources")).andExpect(status().isUnauthorized());
    }

    @Test
    void createResource_asUser_returns403() throws Exception {
        mvc.perform(post("/api/v1/resources")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_RESOURCE))
                .andExpect(status().isForbidden());
    }

    @Test
    void createResource_asAdmin_returns201() throws Exception {
        mvc.perform(post("/api/v1/resources")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_RESOURCE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryName").value("Sale"));
    }
}
