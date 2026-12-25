package projekat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projekat.model.Sala;

import java.util.List;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    // Pronalazenje sala dodeljenih odredjenom ispitu.
    @Query("""
            SELECT s
            FROM Ispit i JOIN i.sale s
            WHERE i.id = :ispitId
            ORDER BY s.id
            """)
    List<Sala> pronadjiPoIspitu(@Param("ispitId") Long ispitId);
}