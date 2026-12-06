package projekat.dto;

import projekat.model.PrijavaIspita;
import projekat.model.PrijavljeniStudent;

public class PrijavaIspitaMapper {

    // Pretvara model prijave ispita u DTO za odgovor klijentu.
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

    // Pretvara model prijavljenog studenta u DTO za nastavnika.
    public static PrijavljeniStudentDTO uPrijavljeniStudentDTO(
            PrijavljeniStudent student) {

        return new PrijavljeniStudentDTO(
                student.getBrojIndeksa(),
                student.getIme(),
                student.getPrezime(),
                student.getDatumPrijave(),
                student.getNazivSale()
        );
    }
}