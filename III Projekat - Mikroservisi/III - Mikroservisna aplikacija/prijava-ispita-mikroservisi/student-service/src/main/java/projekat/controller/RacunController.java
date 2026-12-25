package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import projekat.dto.StudentOdgovorDTO;
import projekat.mapper.StudentMapper;
import projekat.model.Student;
import projekat.service.RacunService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/interno/racuni")
@Tag(
        name = "Studentski racuni",
        description = "Upravljanje studentskim racunima"
)
public class RacunController {

    private final RacunService racunService;

    public RacunController(RacunService racunService) {
        this.racunService = racunService;
    }

    // Zaduzivanje studentskog racuna za prijavu ispita.
    @Operation(
            summary = "Zaduzivanje studentskog racuna",
            description = "Umanjenje stanja racuna za iznos naknade."
    )
    @PostMapping("/{studentId}/zaduzenje")
    public StudentOdgovorDTO zaduziRacun(
            @PathVariable Long studentId,
            @RequestBody BigDecimal iznos) {

        Student student = racunService.zaduziRacun(
                studentId, iznos
        );

        return StudentMapper.uOdgovorDTO(student);
    }
}