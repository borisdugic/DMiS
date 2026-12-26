package projekat.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import projekat.model.Ispit;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class IspitRepositoryTest {

    @Autowired
    private IspitRepository ispitRepository;

    // Provera pronalazenja ispita prema ispitnom roku.
    @Test
    void testPronalazenjaIspitaPremaRoku() {

        Page<Ispit> ispiti = ispitRepository
                .findByIspitniRok_Id(1L, PageRequest.of(0, 10));

        assertFalse(ispiti.isEmpty());

        for (Ispit ispit : ispiti) {

            assertEquals(1L, ispit.getIspitniRok().getId());
        }
    }
}