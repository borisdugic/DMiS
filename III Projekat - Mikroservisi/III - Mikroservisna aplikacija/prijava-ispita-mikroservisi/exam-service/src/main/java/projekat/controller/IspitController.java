package projekat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projekat.dto.IspitOdgovorDTO;
import projekat.dto.IspitZahtevDTO;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.mapper.IspitMapper;
import projekat.model.Ispit;
import projekat.service.IspitService;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/ispiti")
@Tag(
        name = "Ispiti",
        description = "Upravljanje ispitima i filtriranje po rokovima"
)
public class IspitController {

    private final IspitService ispitService;

    public IspitController(IspitService ispitService) {
        this.ispitService = ispitService;
    }

    // Pronalazenje ispita uz filtriranje i stranicenje.
    @Operation(
            summary = "Prikaz svih ispita",
            description = "Pronalazenje ispita uz filtriranje po roku i stranicenje."
    )
    @GetMapping
    public List<IspitOdgovorDTO> pronadjiSve(
            @RequestParam(required = false) Long rokId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ispitService.pronadjiSve(rokId, page, size)
                .stream()
                .map(IspitMapper::uOdgovorDTO)
                .toList();
    }

    // Pronalazenje ispita prema identifikatoru.
    @Operation(
            summary = "Prikaz ispita",
            description = "Pronalazenje ispita prema identifikatoru."
    )
    @GetMapping("/{id}")
    public IspitOdgovorDTO pronadjiPoId(
            @PathVariable Long id) {

        Ispit ispit = ispitService.pronadjiPoId(id);

        if (ispit == null) {
            throw new NoSuchElementException(
                    "Ispit nije pronadjen."
            );
        }

        return IspitMapper.uOdgovorDTO(ispit);
    }

    // Pronalazenje podataka potrebnih za prijavu ispita.
    @Operation(
            summary = "Podaci za prijavu ispita",
            description = "Prikaz ispita, ispitnog roka, sala i ukupnog kapaciteta."
    )
    @GetMapping("/{id}/podaci-za-prijavu")
    public PodaciZaPrijavuDTO pronadjiPodatkeZaPrijavu(
            @PathVariable Long id) {

        return ispitService.pronadjiPodatkeZaPrijavu(id);
    }

    // Dodavanje novog ispita.
    @Operation(
            summary = "Dodavanje ispita",
            description = "Kreiranje novog ispita u odgovarajucem ispitnom roku."
    )
    @PostMapping
    public ResponseEntity<IspitOdgovorDTO> dodajIspit(
            @Valid @RequestBody IspitZahtevDTO zahtev) {

        Ispit ispit = IspitMapper.uModel(zahtev);

        Long id = ispitService.dodajIspit(ispit);

        ispit.setId(id);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(IspitMapper.uOdgovorDTO(ispit));
    }

    // Izmena postojeceg ispita.
    @Operation(
            summary = "Izmena ispita",
            description = "Izmena podataka postojeceg ispita."
    )
    @PutMapping("/{id}")
    public ResponseEntity<Void> izmeniIspit(
            @PathVariable Long id,
            @Valid @RequestBody IspitZahtevDTO zahtev) {

        Ispit ispit = IspitMapper.uModel(zahtev);

        boolean izmenjen = ispitService
                .izmeniIspit(id, ispit);

        if (!izmenjen) {
            throw new NoSuchElementException(
                    "Ispit nije pronadjen."
            );
        }

        return ResponseEntity.noContent().build();
    }

    // Brisanje ispita prema identifikatoru.
    @Operation(
            summary = "Brisanje ispita",
            description = "Brisanje ispita prema identifikatoru."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisiIspit(
            @PathVariable Long id) {

        boolean obrisan = ispitService.obrisiIspit(id);

        if (!obrisan) {
            throw new NoSuchElementException(
                    "Ispit nije pronadjen."
            );
        }

        return ResponseEntity.noContent().build();
    }
}