package projekat.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projekat.model.Zaduzenje;

import java.util.Optional;

public interface ZaduzenjeRepository
        extends JpaRepository<Zaduzenje, Long> {

    // Pronalazenje zaduzenja prema identifikatoru operacije.
    Optional<Zaduzenje> findByOperacijaId(String operacijaId);

    // Pronalazenje zaduzenja uz pesimisticko zakljucavanje.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT z FROM Zaduzenje z
            WHERE z.operacijaId = :operacijaId
            """)
    Optional<Zaduzenje> pronadjiSaZakljucavanjem(
            @Param("operacijaId") String operacijaId);
}