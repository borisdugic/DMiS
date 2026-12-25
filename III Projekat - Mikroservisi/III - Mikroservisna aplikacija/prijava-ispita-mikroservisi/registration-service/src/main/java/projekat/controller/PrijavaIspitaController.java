package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projekat.dto.PrijavaIspitaOdgovorDTO;
import projekat.dto.PrijavaIspitaZahtevDTO;
import projekat.mapper.PrijavaIspitaMapper;
import projekat.model.PrijavaIspita;
import projekat.service.PrijavaIspitaService;

@RestController
@RequestMapping("/api/prijave")
@Tag(
        name = "Prijave ispita",
        description = "Prijavljivanje i odjavljivanje ispita"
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

    // Odjavljivanje ispita i asinhroni povracaj naknade.
    @Operation(
            summary = "Odjavljivanje ispita",
            description = "Odjava ispita uz asinhroni povracaj naknade "
                    + "i azuriranje rasporeda putem RabbitMQ-a."
    )
    @DeleteMapping("/{studentId}/{ispitId}")
    public ResponseEntity<Void> odjaviIspit(
            @PathVariable Long studentId,
            @PathVariable Long ispitId) {

        prijavaIspitaService.odjaviIspit(studentId, ispitId);

        return ResponseEntity.noContent().build();
    }
}