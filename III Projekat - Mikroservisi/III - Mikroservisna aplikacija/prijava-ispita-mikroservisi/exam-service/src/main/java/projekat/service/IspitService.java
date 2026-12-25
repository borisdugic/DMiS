package projekat.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.model.Ispit;
import projekat.model.IspitniRok;
import projekat.repository.IspitRepository;
import projekat.repository.IspitniRokRepository;
import projekat.specification.IspitSpecification;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class IspitService {

    private final IspitRepository ispitRepository;
    private final IspitniRokRepository ispitniRokRepository;

    public IspitService(
            IspitRepository ispitRepository,
            IspitniRokRepository ispitniRokRepository) {

        this.ispitRepository = ispitRepository;
        this.ispitniRokRepository = ispitniRokRepository;
    }

    // Pronalazenje ispita prema ID-u.
    @Transactional(readOnly = true)
    public Ispit pronadjiPoId(Long id) {

        validirajId(id);

        return ispitRepository.findById(id).orElse(null);
    }

    // Pronalazenje podataka potrebnih za prijavu ispita.
    @Transactional(readOnly = true)
    public PodaciZaPrijavuDTO pronadjiPodatkeZaPrijavu(Long id) {

        // Provera identifikatora ispita.
        validirajId(id);

        // Pronalazenje ispita.
        Ispit ispit = ispitRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ispit nije pronadjen."
                ));

        // Pronalazenje ispitnog roka.
        IspitniRok rok = ispit.getIspitniRok();

        // Pretvaranje sala u DTO objekte.
        List<PodaciZaPrijavuDTO.SalaDTO> sale = ispit.getSale()
                .stream()
                .map(sala -> new PodaciZaPrijavuDTO.SalaDTO(
                        sala.getId(),
                        sala.getNaziv(),
                        sala.getKapacitet()
                ))
                .toList();

        // Izracunavanje ukupnog kapaciteta svih sala.
        int ukupanKapacitet = sale.stream()
                .mapToInt(PodaciZaPrijavuDTO.SalaDTO::kapacitet)
                .sum();

        // Vracanje podataka potrebnih za prijavu ispita.
        return new PodaciZaPrijavuDTO(
                ispit.getId(),
                ispit.getNaziv(),
                rok.getId(),
                rok.getPocetakPrijave(),
                rok.getKrajPrijave(),
                ispit.getDatumVreme(),
                sale,
                ukupanKapacitet
        );
    }

    // Pronalazenje ispita uz filtriranje i stranicenje.
    @Transactional(readOnly = true)
    public List<Ispit> pronadjiSve(
            Long rokId, int stranica, int velicina) {

        validirajStranicenje(stranica, velicina);

        if (rokId != null) {
            pronadjiIspitniRok(rokId);
        }

        Pageable pageable = PageRequest.of(
                stranica,
                velicina,
                Sort.by("id").ascending()
        );

        return ispitRepository.findAll(
                IspitSpecification.poIspitnomRoku(rokId),
                pageable
        ).getContent();
    }

    // Dodavanje novog ispita.
    @Transactional
    public Long dodajIspit(Ispit ispit) {

        validirajIspit(ispit);

        IspitniRok rok = pronadjiIspitniRok(
                ispit.getIspitniRok().getId()
        );

        ispit.setIspitniRok(rok);
        validirajDatumIspita(ispit, rok);

        ispit.setId(null);

        return ispitRepository.save(ispit).getId();
    }

    // Izmena podataka postojeceg ispita.
    @Transactional
    public boolean izmeniIspit(Long id, Ispit ispit) {

        validirajId(id);
        validirajIspit(ispit);

        Ispit postojeci = ispitRepository.findById(id)
                .orElse(null);

        if (postojeci == null) {
            return false;
        }

        IspitniRok rok = pronadjiIspitniRok(
                ispit.getIspitniRok().getId()
        );

        validirajDatumIspita(ispit, rok);

        postojeci.setNaziv(ispit.getNaziv());
        postojeci.setNastavnik(ispit.getNastavnik());
        postojeci.setDatumVreme(ispit.getDatumVreme());
        postojeci.setIspitniRok(rok);

        return true;
    }

    // Brisanje postojeceg ispita.
    @Transactional
    public boolean obrisiIspit(Long id) {

        validirajId(id);

        Ispit ispit = ispitRepository.findById(id)
                .orElse(null);

        if (ispit == null) {
            return false;
        }

        if (!ispit.getSale().isEmpty()) {
            throw new IllegalStateException(
                    "Ispit se ne moze obrisati jer su mu dodeljene sale."
            );
        }

        ispitRepository.delete(ispit);

        return true;
    }

    // Pronalazenje i provera postojanja ispitnog roka.
    private IspitniRok pronadjiIspitniRok(Long rokId) {

        if (rokId == null || rokId <= 0) {
            throw new IllegalArgumentException(
                    "ID ispitnog roka mora biti pozitivan."
            );
        }

        return ispitniRokRepository.findById(rokId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ispitni rok ne postoji."
                ));
    }

    // Validacija identifikatora ispita.
    private void validirajId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }
    }

    // Validacija parametara stranicenja.
    private void validirajStranicenje(int stranica, int velicina) {

        if (stranica < 0) {
            throw new IllegalArgumentException(
                    "Broj stranice ne moze biti negativan."
            );
        }

        if (velicina <= 0) {
            throw new IllegalArgumentException(
                    "Velicina stranice mora biti pozitivna."
            );
        }
    }

    // Validacija osnovnih podataka o ispitu.
    private void validirajIspit(Ispit ispit) {

        if (ispit == null) {
            throw new IllegalArgumentException(
                    "Podaci o ispitu su obavezni."
            );
        }

        if (ispit.getNaziv() == null
                || ispit.getNaziv().isBlank()
                || ispit.getNaziv().length() > 100) {

            throw new IllegalArgumentException(
                    "Naziv ispita mora imati od 1 do 100 karaktera."
            );
        }

        if (ispit.getNastavnik() == null
                || ispit.getNastavnik().isBlank()
                || ispit.getNastavnik().length() > 100) {

            throw new IllegalArgumentException(
                    "Ime nastavnika mora imati od 1 do 100 karaktera."
            );
        }

        if (ispit.getDatumVreme() == null) {
            throw new IllegalArgumentException(
                    "Datum i vreme ispita su obavezni."
            );
        }

        if (ispit.getIspitniRok() == null
                || ispit.getIspitniRok().getId() == null
                || ispit.getIspitniRok().getId() <= 0) {

            throw new IllegalArgumentException(
                    "Ispitni rok mora biti ispravno definisan."
            );
        }
    }

    // Provera da li se datum ispita nalazi unutar ispitnog roka.
    private void validirajDatumIspita(
            Ispit ispit, IspitniRok rok) {

        LocalDate datumIspita = ispit.getDatumVreme().toLocalDate();

        if (datumIspita.isBefore(rok.getPocetakRoka())
                || datumIspita.isAfter(rok.getKrajRoka())) {

            throw new IllegalArgumentException(
                    "Datum ispita mora biti unutar ispitnog roka."
            );
        }
    }
}