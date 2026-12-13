package projekat.controller;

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
public class PrijavaIspitaController {

    private final PrijavaIspitaService prijavaIspitaService;

    public PrijavaIspitaController(
            PrijavaIspitaService prijavaIspitaService) {

        this.prijavaIspitaService = prijavaIspitaService;
    }

    // Prijavljivanje ispita i naplata naknade.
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
    @DeleteMapping("/{studentId}/{ispitId}")
    public ResponseEntity<Void> odjaviIspit(
            @PathVariable Long studentId,
            @PathVariable Long ispitId) {

        prijavaIspitaService.odjaviIspit(studentId, ispitId);

        return ResponseEntity.noContent().build();
    }

    // Rasporedjivanje prijavljenih studenata po salama.
    @PostMapping("/raspored/{ispitId}")
    public ResponseEntity<Void> rasporediStudente(
            @PathVariable Long ispitId) {

        prijavaIspitaService.rasporediStudente(ispitId);

        return ResponseEntity.noContent().build();
    }

    // Pronalazenje liste prijavljenih studenata za ispit.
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