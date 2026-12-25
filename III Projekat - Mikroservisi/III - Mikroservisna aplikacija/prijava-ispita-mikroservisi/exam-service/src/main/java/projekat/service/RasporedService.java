package projekat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.model.Raspored;
import projekat.repository.RasporedRepository;

import java.util.List;

@Service
public class RasporedService {

    private final RasporedRepository rasporedRepository;

    public RasporedService(RasporedRepository rasporedRepository) {
        this.rasporedRepository = rasporedRepository;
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

        if (ispitId == null || ispitId <= 0) {
            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }

        return rasporedRepository
                .findByIspitIdOrderByPrijavaIdAsc(ispitId);
    }
}