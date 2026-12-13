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
    Optional<PrijavaIspita> findByStudent_IdAndIspit_Id(
            Long studentId, Long ispitId);

    // Brojanje prijava za odredjeni ispit.
    long countByIspit_Id(Long ispitId);

    // Brojanje prijavljenih ispita studenta u ispitnom roku.
    @Query("""
            SELECT COUNT(p)
            FROM PrijavaIspita p
            WHERE p.student.id = :studentId
            AND p.ispit.ispitniRok.id = :rokId
            """)
    long prebrojPrijavePoStudentuIRoku(
            @Param("studentId") Long studentId,
            @Param("rokId") Long rokId);

    // Pronalazenje prijava prema redosledu prijavljivanja.
    List<PrijavaIspita> findByIspit_IdOrderByDatumPrijaveAscIdAsc(
            Long ispitId);

    // Pronalazenje prijava sa studentima i salama bez N+1 problema.
    @Query("""
            SELECT p
            FROM PrijavaIspita p
            JOIN FETCH p.student s
            LEFT JOIN FETCH p.sala
            WHERE p.ispit.id = :ispitId
            ORDER BY s.prezime, s.ime, s.brojIndeksa
            """)
    List<PrijavaIspita> pronadjiPrijavljeneStudente(
            @Param("ispitId") Long ispitId);
}