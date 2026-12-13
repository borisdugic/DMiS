package projekat.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import projekat.model.PrijavaIspita;
import projekat.model.Student;
import projekat.repository.PrijavaIspitaRepository;
import projekat.repository.StudentRepository;
import projekat.service.PrijavaIspitaService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PrijavaIspitaIntegrationTest {

    @Autowired
    private PrijavaIspitaService prijavaIspitaService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PrijavaIspitaRepository prijavaIspitaRepository;

    // Provera prijave ispita i naplate naknade.
    @Test
    void testPrijaveIspita() {

        Long studentId = 7L;
        Long ispitId = 1L;

        PrijavaIspita prijava = prijavaIspitaService
                .prijaviIspit(studentId, ispitId);

        studentRepository.flush();

        assertNotNull(prijava.getId());

        assertTrue(prijavaIspitaRepository
                .findByStudent_IdAndIspit_Id(studentId, ispitId)
                .isPresent());

        Student student = studentRepository
                .findById(studentId)
                .orElseThrow();

        assertEquals(0, new BigDecimal("1300.00")
                .compareTo(prijava.getNaknada()));

        assertEquals(0, new BigDecimal("8700.00")
                .compareTo(student.getStanjeRacuna()));
    }
}