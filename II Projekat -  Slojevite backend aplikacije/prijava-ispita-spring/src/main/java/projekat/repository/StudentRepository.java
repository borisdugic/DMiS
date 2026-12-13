package projekat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import projekat.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

}