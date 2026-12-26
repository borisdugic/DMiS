package projekat.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import projekat.model.PrijavaIspita;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class PrijavaIspitaRepositoryTest {

    @Autowired
    private PrijavaIspitaRepository prijavaIspitaRepository;

    // Provera cuvanja i pronalazenja prijave ispita.
    @Test
    void testPronalazenjaPrijavljenihStudenata() {

        PrijavaIspita prijava = new PrijavaIspita();

        prijava.setStudentId(358001L);
        prijava.setIspitId(358001L);
        prijava.setIspitniRokId(1L);
        prijava.setOperacijaId(UUID.randomUUID().toString());
        prijava.setDatumPrijave(LocalDateTime.now());
        prijava.setNaknada(new BigDecimal("1300.00"));

        prijavaIspitaRepository.saveAndFlush(prijava);

        List<PrijavaIspita> prijave =
                prijavaIspitaRepository.findByIspitId(358001L);

        assertFalse(prijave.isEmpty());

        assertEquals(358001L, prijave.getFirst().getStudentId());
        assertEquals(358001L, prijave.getFirst().getIspitId());
    }

    // Provera brojanja prijava za odredjeni ispit.
    @Test
    void testBrojanjaPrijava() {

        PrijavaIspita prijava = new PrijavaIspita();

        prijava.setStudentId(358002L);
        prijava.setIspitId(358002L);
        prijava.setIspitniRokId(1L);
        prijava.setOperacijaId(UUID.randomUUID().toString());
        prijava.setDatumPrijave(LocalDateTime.now());
        prijava.setNaknada(new BigDecimal("1300.00"));

        prijavaIspitaRepository.saveAndFlush(prijava);

        long brojPrijava =
                prijavaIspitaRepository.countByIspitId(358002L);

        assertEquals(1L, brojPrijava);
    }
}