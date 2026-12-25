package projekat.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import projekat.model.PrijavaIspita;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class PrijavaIspitaRepositoryTest {

    @Autowired
    private PrijavaIspitaRepository prijavaIspitaRepository;

    // Provera pronalazenja prijavljenih studenata za ispit.
    @Test
    void testPronalazenjaPrijavljenihStudenata() {

        List<PrijavaIspita> prijave =
                prijavaIspitaRepository.pronadjiPrijavljeneStudente(1L);

        assertFalse(prijave.isEmpty());

        for (PrijavaIspita prijava : prijave) {
            assertEquals(1L, prijava.getIspit().getId());
        }
    }
}