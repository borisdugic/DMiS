package projekat.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import projekat.model.Student;
import projekat.service.StudentService;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    // Provera uspesnog pronalazenja studenta.
    @Test
    void testPronalazenjaStudenta() throws Exception {

        Student student = new Student();

        student.setId(1L);
        student.setBrojIndeksa("358/2026");
        student.setIme("Test");
        student.setPrezime("Student");
        student.setStanjeRacuna(new BigDecimal("10000.00"));

        when(studentService.pronadjiPoId(1L))
                .thenReturn(student);

        mockMvc.perform(get("/api/studenti/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.brojIndeksa").value("358/2026"));
    }

    // Provera pronalazenja nepostojeceg studenta.
    @Test
    void testNepostojecegStudenta() throws Exception {

        when(studentService.pronadjiPoId(999L))
                .thenReturn(null);

        mockMvc.perform(get("/api/studenti/999"))
                .andExpect(status().isNotFound());
    }
}