package projekat.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projekat.model.Student;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Pronalazenje studenta uz pesimisticko zakljucavanje.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Student s WHERE s.id = :id")
    Optional<Student> pronadjiPoIdSaZakljucavanjem(@Param("id") Long id);
}