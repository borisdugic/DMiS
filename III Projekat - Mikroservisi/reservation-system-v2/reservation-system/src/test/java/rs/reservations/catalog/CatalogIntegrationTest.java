package rs.reservations.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogIntegrationTest {

    static final String UPDATE = """
            {"name":"Projektor Epson X","inventoryCode":"OPR-001","location":"Magacin","categoryId":3}
            """;

    @Autowired MockMvc mvc;

    @Test
    void search_filtersByCapacity() throws Exception {
        mvc.perform(get("/api/v1/resources").param("minCapacity", "10").with(httpBasic("ana", "lozinka")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].inventoryCode").value("SALA-A"));
    }

    @Test
    void userCannotChangeResource_returns403() throws Exception {
        mvc.perform(put("/api/v1/resources/5").with(httpBasic("ana", "lozinka"))
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isForbidden());
    }

    /** ETag / If-Match: izmena sa zastarelom verzijom se odbija sa 412. */
    @Test
    void updateWithStaleVersion_returns412() throws Exception {
        mvc.perform(get("/api/v1/resources/5").with(httpBasic("admin", "lozinka")))
                .andExpect(status().isOk())
                .andExpect(header().string("ETag", "\"0\""));

        mvc.perform(put("/api/v1/resources/5").with(httpBasic("admin", "lozinka")).header("If-Match", "\"0\"")
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isOk())
                .andExpect(header().string("ETag", "\"1\""));

        mvc.perform(put("/api/v1/resources/5").with(httpBasic("admin", "lozinka")).header("If-Match", "\"0\"")
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE))
                .andExpect(status().isPreconditionFailed());
    }
}
