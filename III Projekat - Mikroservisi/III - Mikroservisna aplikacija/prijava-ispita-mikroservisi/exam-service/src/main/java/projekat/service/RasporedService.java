package projekat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.dto.PrijavaZaRasporedDTO;
import projekat.model.Raspored;
import projekat.model.Sala;
import projekat.repository.IspitRepository;
import projekat.repository.RasporedRepository;
import projekat.repository.SalaRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class RasporedService {

    private final RasporedRepository rasporedRepository;
    private final IspitRepository ispitRepository;
    private final SalaRepository salaRepository;

    public RasporedService(
            RasporedRepository rasporedRepository,
            IspitRepository ispitRepository,
            SalaRepository salaRepository) {

        this.rasporedRepository = rasporedRepository;
        this.ispitRepository = ispitRepository;
        this.salaRepository = salaRepository;
    }

    // Rasporedjivanje prijavljenih studenata po salama.
    @Transactional
    public void rasporediStudente(
            Long ispitId,
            List<PrijavaZaRasporedDTO> prijave) {

        // 1. Provera identifikatora ispita.
        validirajIspitId(ispitId);

        // 2. Provera postojanja i zakljucavanje ispita.
        ispitRepository.pronadjiPoIdSaZakljucavanjem(ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ispit nije pronadjen."
                ));

        // 3. Pronalazenje sala dodeljenih ispitu.
        List<Sala> sale = salaRepository
                .pronadjiPoIspitu(ispitId);

        if (sale.isEmpty()) {

            throw new IllegalStateException(
                    "Ispitu nisu dodeljene sale."
            );
        }

        // 4. Provera prosledjene liste prijava.
        if (prijave == null) {

            throw new IllegalArgumentException(
                    "Lista prijava je obavezna."
            );
        }

        // 5. Izracunavanje ukupnog kapaciteta ispita.
        int ukupanKapacitet = 0;

        for (Sala sala : sale) {
            ukupanKapacitet += sala.getKapacitet();
        }

        // 6. Provera raspolozivog kapaciteta.
        if (prijave.size() > ukupanKapacitet) {

            throw new IllegalStateException(
                    "Broj prijava premasuje kapacitet ispita."
            );
        }

        // 7. Uklanjanje prethodnog rasporeda.
        rasporedRepository.deleteByIspitId(ispitId);
        rasporedRepository.flush();

        // 8. Priprema liste novih rasporeda.
        List<Raspored> rasporedi = new ArrayList<>();

        int indeksPrijave = 0;

        // 9. Rasporedjivanje studenata prema kapacitetu sala.
        for (Sala sala : sale) {

            for (int i = 0; i < sala.getKapacitet()
                    && indeksPrijave < prijave.size(); i++) {

                PrijavaZaRasporedDTO prijava =
                        prijave.get(indeksPrijave);

                Raspored raspored = new Raspored();

                raspored.setPrijavaId(prijava.prijavaId());
                raspored.setStudentId(prijava.studentId());
                raspored.setIspitId(ispitId);
                raspored.setSalaId(sala.getId());

                rasporedi.add(raspored);

                indeksPrijave++;
            }
        }

        // 10. Cuvanje novog rasporeda u bazi podataka.
        rasporedRepository.saveAll(rasporedi);
    }

    // Uklanjanje studenta iz rasporeda nakon odjave ispita.
    @Transactional
    public void ukloniIzRasporeda(Long prijavaId) {

        if (prijavaId == null || prijavaId <= 0) {

            throw new IllegalArgumentException(
                    "ID prijave mora biti pozitivan."
            );
        }

        rasporedRepository.deleteByPrijavaId(prijavaId);
    }

    // Pronalazenje rasporeda studenata za odredjeni ispit.
    @Transactional(readOnly = true)
    public List<Raspored> pronadjiRaspored(Long ispitId) {

        validirajIspitId(ispitId);

        return rasporedRepository
                .findByIspitIdOrderByPrijavaIdAsc(ispitId);
    }

    // Pronalazenje naziva sala prema identifikatorima prijava.
    @Transactional(readOnly = true)
    public Map<Long, String> pronadjiNaziveSala(Long ispitId) {

        validirajIspitId(ispitId);

        List<Raspored> rasporedi = rasporedRepository
                .findByIspitIdOrderByPrijavaIdAsc(ispitId);

        List<Sala> sale = salaRepository
                .pronadjiPoIspitu(ispitId);

        Map<Long, String> naziviSala = new HashMap<>();

        for (Sala sala : sale) {
            naziviSala.put(sala.getId(), sala.getNaziv());
        }

        Map<Long, String> rezultat = new HashMap<>();

        for (Raspored raspored : rasporedi) {

            rezultat.put(
                    raspored.getPrijavaId(),
                    naziviSala.get(raspored.getSalaId())
            );
        }

        return rezultat;
    }

    // Validacija identifikatora ispita.
    private void validirajIspitId(Long ispitId) {

        if (ispitId == null || ispitId <= 0) {

            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }
    }
}