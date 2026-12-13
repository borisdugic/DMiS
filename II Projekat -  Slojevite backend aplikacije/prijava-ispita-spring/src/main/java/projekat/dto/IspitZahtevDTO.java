package projekat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class IspitZahtevDTO {

    @NotBlank(message = "Naziv ispita je obavezan.")
    @Size(max = 100, message = "Naziv ispita moze imati najvise 100 karaktera.")
    private String naziv;

    @NotBlank(message = "Nastavnik je obavezan.")
    @Size(max = 100, message = "Nastavnik moze imati najvise 100 karaktera.")
    private String nastavnik;

    @NotNull(message = "Datum i vreme ispita su obavezni.")
    private LocalDateTime datumVreme;

    @NotNull(message = "ID ispitnog roka je obavezan.")
    @Positive(message = "ID ispitnog roka mora biti pozitivan.")
    private Long ispitniRokId;

    public IspitZahtevDTO() {
    }

    public IspitZahtevDTO(String naziv, String nastavnik,
                          LocalDateTime datumVreme, Long ispitniRokId) {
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