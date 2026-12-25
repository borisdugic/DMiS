package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projekat.dto.PrijavaZaRasporedDTO;
import projekat.service.RasporedService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/interno/raspored")
@Tag(
        name = "Raspored",
        description = "Rasporedjivanje studenata po salama"
)
public class RasporedController {

    private final RasporedService rasporedService;

    public RasporedController(RasporedService rasporedService) {
        this.rasporedService = rasporedService;
    }

    // Rasporedjivanje prijavljenih studenata po salama.
    @Operation(
            summary = "Rasporedjivanje studenata",
            description = "Rasporedjivanje prema kapacitetu sala."
    )
    @PostMapping("/{ispitId}")
    public ResponseEntity<Void> rasporediStudente(
            @PathVariable Long ispitId,
            @Valid @RequestBody
            List<@NotNull @Valid PrijavaZaRasporedDTO> prijave) {

        rasporedService.rasporediStudente(
                ispitId, prijave
        );

        return ResponseEntity.noContent().build();
    }

    // Pronalazenje naziva sala za prijavljene studente.
    @Operation(
            summary = "Prikaz dodeljenih sala",
            description = "Pronalazenje naziva sala prema prijavama."
    )
    @GetMapping("/{ispitId}")
    public Map<Long, String> pronadjiNaziveSala(
            @PathVariable Long ispitId) {

        return rasporedService.pronadjiNaziveSala(ispitId);
    }
}