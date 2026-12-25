package projekat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projekat.model.PrijavaIspita;

import java.util.List;
import java.util.Optional;

public interface PrijavaIspitaRepository
        extends JpaRepository<PrijavaIspita, Long> {

    // Pronalazenje prijave odredjenog studenta za odredjeni ispit.
    Optional<PrijavaIspita> findByStudentIdAndIspitId(
            Long studentId, Long ispitId);

    // Brojanje prijava za odredjeni ispit.
    long countByIspitId(Long ispitId);

    // Brojanje prijavljenih ispita studenta u ispitnom roku.
    @Query("""
            SELECT COUNT(p)
            FROM PrijavaIspita p
            WHERE p.studentId = :studentId
            AND p.ispitniRokId = :rokId
            """)
    long prebrojPrijavePoStudentuIRoku(
            @Param("studentId") Long studentId,
            @Param("rokId") Long rokId);

    // Pronalazenje prijava prema redosledu prijavljivanja.
    List<PrijavaIspita> findByIspitIdOrderByDatumPrijaveAscIdAsc(
            Long ispitId);

    // Pronalazenje svih prijava za odredjeni ispit.
    List<PrijavaIspita> findByIspitId(Long ispitId);
}