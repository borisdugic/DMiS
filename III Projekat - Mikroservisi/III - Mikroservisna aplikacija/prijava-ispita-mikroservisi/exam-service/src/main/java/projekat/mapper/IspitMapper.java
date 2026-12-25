package projekat.mapper;

import projekat.dto.IspitOdgovorDTO;
import projekat.dto.IspitZahtevDTO;
import projekat.model.Ispit;
import projekat.model.IspitniRok;

public final class IspitMapper {

    private IspitMapper() {
    }

    // Mapiranje entiteta ispita u DTO odgovor.
    public static IspitOdgovorDTO uOdgovorDTO(Ispit ispit) {

        return new IspitOdgovorDTO(
                ispit.getId(),
                ispit.getNaziv(),
                ispit.getNastavnik(),
                ispit.getDatumVreme(),
                ispit.getIspitniRok().getId()
        );
    }

    // Mapiranje DTO zahteva u entitet ispita.
    public static Ispit uModel(IspitZahtevDTO zahtev) {

        Ispit ispit = new Ispit();

        ispit.setNaziv(zahtev.getNaziv());
        ispit.setNastavnik(zahtev.getNastavnik());
        ispit.setDatumVreme(zahtev.getDatumVreme());

        IspitniRok rok = new IspitniRok();
        rok.setId(zahtev.getIspitniRokId());

        ispit.setIspitniRok(rok);

        return ispit;
    }
}