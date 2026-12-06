package projekat.dto;

import java.time.LocalDateTime;

public class IspitZahtevDTO {

    private String naziv;
    private String nastavnik;
    private LocalDateTime datumVreme;
    private Long ispitniRokId;

    public IspitZahtevDTO() {
    }

    public IspitZahtevDTO(String naziv, String nastavnik, LocalDateTime datumVreme, Long ispitniRokId) {
        this.naziv = naziv;
        this.nastavnik = nastavnik;
        this.datumVreme = datumVreme;
        this.ispitniRokId = ispitniRokId;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getNastavnik() {
        return nastavnik;
    }

    public void setNastavnik(String nastavnik) {
        this.nastavnik = nastavnik;
    }

    public LocalDateTime getDatumVreme() {
        return datumVreme;
    }

    public void setDatumVreme(LocalDateTime datumVreme) {
        this.datumVreme = datumVreme;
    }

    public Long getIspitniRokId() {
        return ispitniRokId;
    }

    public void setIspitniRokId(Long ispitniRokId) {
        this.ispitniRokId = ispitniRokId;
    }
}