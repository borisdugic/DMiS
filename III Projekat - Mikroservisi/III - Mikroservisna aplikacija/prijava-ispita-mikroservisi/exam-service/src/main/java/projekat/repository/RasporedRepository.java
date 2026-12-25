package projekat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import projekat.model.Raspored;

import java.util.List;
import java.util.Optional;

public interface RasporedRepository
        extends JpaRepository<Raspored, Long> {

    // Pronalazenje rasporeda prema identifikatoru prijave.
    Optional<Raspored> findByPrijavaId(Long prijavaId);

    // Pronalazenje svih rasporedjenih studenata za ispit.
    List<Raspored> findByIspitIdOrderByPrijavaIdAsc(Long ispitId);

    // Brojanje rasporedjenih studenata u odredjenoj sali.
    long countByIspitIdAndSalaId(Long ispitId, Long salaId);

    // Brisanje rasporeda prema identifikatoru prijave.
    long deleteByPrijavaId(Long prijavaId);

    // Brisanje postojeceg rasporeda za odredjeni ispit.
    long deleteByIspitId(Long ispitId);
}