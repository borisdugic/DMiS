package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projekat.dto.PrijavaIspitaOdgovorDTO;
import projekat.dto.PrijavaIspitaZahtevDTO;
import projekat.dto.PrijavljeniStudentDTO;
import projekat.mapper.PrijavaIspitaMapper;
import projekat.model.PrijavaIspita;
import projekat.service.PrijavaIspitaService;

import java.util.List;

@RestController
@RequestMapping("/api/prijave")
@Tag(
        name = "Prijave ispita",
        description = "Prijavljivanje, odjavljivanje i raspored studenata"
)
public class PrijavaIspitaController {

    private final PrijavaIspitaService prijavaIspitaService;

    public PrijavaIspitaController(
            PrijavaIspitaService prijavaIspitaService) {

        this.prijavaIspitaService = prijavaIspitaService;
    }

    // Prijavljivanje ispita i naplata naknade.
    @Operation(
            summary = "Prijavljivanje ispita",
            description = "Prijavljivanje ispita uz naplatu naknade studentu."
    )
    @PostMapping
    public ResponseEntity<PrijavaIspitaOdgovorDTO> prijaviIspit(
            @Valid @RequestBody PrijavaIspitaZahtevDTO zahtev) {

        PrijavaIspita prijava = prijavaIspitaService.prijaviIspit(
                zahtev.getStudentId(),
                zahtev.getIspitId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PrijavaIspitaMapper.uOdgovorDTO(prijava));
    }

    // Odjavljivanje ispita i povracaj naknade.
    @Operation(
            summary = "Odjavljivanje ispita",
            description = "Odjavljivanje ispita uz povracaj naknade studentu."
    )
    @DeleteMapping("/{studentId}/{ispitId}")
    public ResponseEntity<Void> odjaviIspit(
            @PathVariable Long studentId,
            @PathVariable Long ispitId) {

        prijavaIspitaService.odjaviIspit(studentId, ispitId);

        return ResponseEntity.noContent().build();
    }

    // Rasporedjivanje prijavljenih studenata po salama.
    @Operation(
            summary = "Raspored studenata po salama",
            description = "Rasporedjivanje studenata prema kapacitetu sala."
    )
    @PostMapping("/raspored/{ispitId}")
    public ResponseEntity<Void> rasporediStudente(
            @PathVariable Long ispitId) {

        prijavaIspitaService.rasporediStudente(ispitId);

        return ResponseEntity.noContent().build();
    }

    // Pronalazenje liste prijavljenih studenata za ispit.
    @Operation(
            summary = "Lista prijavljenih studenata",
            description = "Prikaz prijavljenih studenata i dodeljenih sala."
    )
    @GetMapping("/ispit/{ispitId}")
    public List<PrijavljeniStudentDTO> pronadjiPrijavljeneStudente(
            @PathVariable Long ispitId) {

        return prijavaIspitaService
                .pronadjiPrijavljeneStudente(ispitId)
                .stream()
                .map(PrijavaIspitaMapper::uPrijavljeniStudentDTO)
                .toList();
    }
}