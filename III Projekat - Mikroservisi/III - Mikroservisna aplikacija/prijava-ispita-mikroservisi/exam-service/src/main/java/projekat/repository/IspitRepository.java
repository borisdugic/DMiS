package projekat.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projekat.model.Ispit;

import java.util.Optional;

public interface IspitRepository extends JpaRepository<Ispit, Long>,
        JpaSpecificationExecutor<Ispit> {

    // Pronalazenje ispita prema ispitnom roku.
    Page<Ispit> findByIspitniRok_Id(Long rokId, Pageable pageable);

    // Pronalazenje ispita uz pesimisticko zakljucavanje.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Ispit i WHERE i.id = :id")
    Optional<Ispit> pronadjiPoIdSaZakljucavanjem(@Param("id") Long id);

    // Povecavanje verzije ispita uz proveru postojece verzije.
    @Modifying
    @Query("""
            UPDATE Ispit i
            SET i.version = i.version + 1
            WHERE i.id = :id
            AND i.version = :version
            """)
    int azurirajVerziju(@Param("id") Long id,
                        @Param("version") Long version);
}