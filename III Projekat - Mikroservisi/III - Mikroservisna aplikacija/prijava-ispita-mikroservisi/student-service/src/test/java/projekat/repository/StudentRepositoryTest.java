package projekat.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import projekat.model.Student;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    // Provera pronalazenja studenta prema identifikatoru.
    @Test
    void testPronalazenjaStudenta() {

        Student student = studentRepository.findById(1L)
                .orElseThrow();

        assertEquals(1L, student.getId());
        assertNotNull(student.getBrojIndeksa());
    }
}