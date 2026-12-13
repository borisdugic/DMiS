package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projekat.dto.StudentOdgovorDTO;
import projekat.dto.StudentZahtevDTO;
import projekat.mapper.StudentMapper;
import projekat.model.Student;
import projekat.service.StudentService;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/studenti")
@Tag(
        name = "Studenti",
        description = "Upravljanje podacima o studentima"
)
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Pronalazenje svih studenata uz stranicenje.
    @Operation(
            summary = "Prikaz svih studenata",
            description = "Pronalazenje studenata uz stranicenje."
    )
    @GetMapping
    public List<StudentOdgovorDTO> pronadjiSve(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return studentService.pronadjiSve(page, size)
                .stream()
                .map(StudentMapper::uOdgovorDTO)
                .toList();
    }

    // Pronalazenje studenta prema identifikatoru.
    @Operation(
            summary = "Prikaz studenta",
            description = "Pronalazenje studenta prema identifikatoru."
    )
    @GetMapping("/{id}")
    public StudentOdgovorDTO pronadjiPoId(
            @PathVariable Long id) {

        Student student = studentService.pronadjiPoId(id);

        if (student == null) {
            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );
        }

        return StudentMapper.uOdgovorDTO(student);
    }

    // Dodavanje novog studenta.
    @Operation(
            summary = "Dodavanje studenta",
            description = "Kreiranje novog studenta."
    )
    @PostMapping
    public ResponseEntity<StudentOdgovorDTO> dodajStudenta(
            @Valid @RequestBody StudentZahtevDTO zahtev) {

        Student student = StudentMapper.uModel(zahtev);

        Long id = studentService.dodajStudenta(student);

        student.setId(id);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(StudentMapper.uOdgovorDTO(student));
    }

    // Izmena postojeceg studenta.
    @Operation(
            summary = "Izmena studenta",
            description = "Izmena podataka postojeceg studenta."
    )
    @PutMapping("/{id}")
    public ResponseEntity<Void> izmeniStudenta(
            @PathVariable Long id,
            @Valid @RequestBody StudentZahtevDTO zahtev) {

        Student student = StudentMapper.uModel(zahtev);

        boolean izmenjen = studentService
                .izmeniStudenta(id, student);

        if (!izmenjen) {
            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );
        }

        return ResponseEntity.noContent().build();
    }

    // Brisanje studenta prema identifikatoru.
    @Operation(
            summary = "Brisanje studenta",
            description = "Brisanje studenta prema identifikatoru."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisiStudenta(
            @PathVariable Long id) {

        boolean obrisan = studentService.obrisiStudenta(id);

        if (!obrisan) {
            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );
        }

        return ResponseEntity.noContent().build();
    }
}