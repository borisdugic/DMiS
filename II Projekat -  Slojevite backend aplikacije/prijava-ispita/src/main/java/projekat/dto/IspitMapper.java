package projekat.dto;

import projekat.model.Ispit;

public class IspitMapper {

    // Pretvara model ispita u DTO za odgovor klijentu.
    public static IspitOdgovorDTO uOdgovorDTO(Ispit ispit) {

        return new IspitOdgovorDTO(
                ispit.getId(),
                ispit.getNaziv(),
                ispit.getNastavnik(),
                ispit.getDatumVreme(),
                ispit.getIspitniRokId()
        );
    }

    // Pretvara DTO zahteva u model ispita.
    public static Ispit uModel(IspitZahtevDTO zahtev) {

        if (zahtev == null) {
            throw new IllegalArgumentException("Zahtev nije prosledjen.");
        }

        Ispit ispit = new Ispit();

        ispit.setNaziv(zahtev.getNaziv());
        ispit.setNastavnik(zahtev.getNastavnik());
        ispit.setDatumVreme(zahtev.getDatumVreme());
        ispit.setIspitniRokId(zahtev.getIspitniRokId());

        return ispit;
    }
}