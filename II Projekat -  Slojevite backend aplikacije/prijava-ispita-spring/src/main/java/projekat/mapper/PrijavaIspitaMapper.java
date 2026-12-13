package projekat.mapper;

import projekat.dto.PrijavaIspitaOdgovorDTO;
import projekat.dto.PrijavljeniStudentDTO;
import projekat.model.PrijavaIspita;

public final class PrijavaIspitaMapper {

    private PrijavaIspitaMapper() {
    }

    // Mapiranje entiteta prijave ispita u DTO odgovor.
    public static PrijavaIspitaOdgovorDTO uOdgovorDTO(
            PrijavaIspita prijava) {

        Long salaId = null;

        if (prijava.getSala() != null) {
            salaId = prijava.getSala().getId();
        }

        return new PrijavaIspitaOdgovorDTO(
                prijava.getId(),
                prijava.getStudent().getId(),
                prijava.getIspit().getId(),
                salaId,
                prijava.getDatumPrijave(),
                prijava.getNaknada()
        );
    }

    // Mapiranje prijave ispita u DTO prijavljenog studenta.
    public static PrijavljeniStudentDTO uPrijavljeniStudentDTO(
            PrijavaIspita prijava) {

        String nazivSale = null;

        if (prijava.getSala() != null) {
            nazivSale = prijava.getSala().getNaziv();
        }

        return new PrijavljeniStudentDTO(
                prijava.getStudent().getBrojIndeksa(),
                prijava.getStudent().getIme(),
                prijava.getStudent().getPrezime(),
                prijava.getDatumPrijave(),
                nazivSale
        );
    }
}