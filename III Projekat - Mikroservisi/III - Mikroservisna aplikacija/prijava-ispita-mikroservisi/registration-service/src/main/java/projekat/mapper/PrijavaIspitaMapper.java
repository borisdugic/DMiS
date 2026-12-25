package projekat.mapper;

import projekat.dto.PrijavaIspitaOdgovorDTO;
import projekat.dto.PrijavljeniStudentDTO;
import projekat.dto.StudentOdgovorDTO;
import projekat.model.PrijavaIspita;

public final class PrijavaIspitaMapper {

    private PrijavaIspitaMapper() {
    }

    // Mapiranje entiteta prijave ispita u DTO odgovor.
    public static PrijavaIspitaOdgovorDTO uOdgovorDTO(
            PrijavaIspita prijava) {

        return new PrijavaIspitaOdgovorDTO(
                prijava.getId(),
                prijava.getStudentId(),
                prijava.getIspitId(),
                prijava.getSalaId(),
                prijava.getDatumPrijave(),
                prijava.getNaknada()
        );
    }

    // Mapiranje prijave ispita u DTO prijavljenog studenta.
    public static PrijavljeniStudentDTO uPrijavljeniStudentDTO(
            PrijavaIspita prijava,
            StudentOdgovorDTO student,
            String nazivSale) {

        return new PrijavljeniStudentDTO(
                student.getBrojIndeksa(),
                student.getIme(),
                student.getPrezime(),
                prijava.getDatumPrijave(),
                nazivSale
        );
    }
}