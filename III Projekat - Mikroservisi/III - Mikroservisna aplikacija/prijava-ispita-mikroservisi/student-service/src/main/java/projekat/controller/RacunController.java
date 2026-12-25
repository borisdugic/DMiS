package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import projekat.dto.StudentOdgovorDTO;
import projekat.dto.ZaduzenjeZahtevDTO;
import projekat.mapper.StudentMapper;
import projekat.model.Student;
import projekat.service.RacunService;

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

    // Zaduzivanje studentskog racuna i evidentiranje operacije.
    @Operation(
            summary = "Zaduzivanje studentskog racuna",
            description = "Naplata naknade uz evidentiranje operacije."
    )
    @PostMapping("/{studentId}/zaduzenje")
    public StudentOdgovorDTO zaduziRacun(
            @PathVariable Long studentId,
            @Valid @RequestBody ZaduzenjeZahtevDTO zahtev) {

        Student student = racunService.zaduziRacun(
                studentId, zahtev
        );

        return StudentMapper.uOdgovorDTO(student);
    }
}