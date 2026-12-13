package projekat.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class StudentZahtevDTO {

    @NotBlank(message = "Broj indeksa je obavezan.")
    @Size(max = 20, message = "Broj indeksa moze imati najvise 20 karaktera.")
    private String brojIndeksa;

    @NotBlank(message = "Ime studenta je obavezno.")
    @Size(max = 50, message = "Ime moze imati najvise 50 karaktera.")
    private String ime;

    @NotBlank(message = "Prezime studenta je obavezno.")
    @Size(max = 50, message = "Prezime moze imati najvise 50 karaktera.")
    private String prezime;

    @NotNull(message = "Stanje racuna je obavezno.")
    @DecimalMin(value = "0.00", message = "Stanje racuna ne moze biti negativno.")
    @Digits(integer = 8, fraction = 2,
            message = "Stanje racuna moze imati najvise 8 celih i 2 decimalne cifre.")
    private BigDecimal stanjeRacuna;

    public StudentZahtevDTO() {
    }

    public StudentZahtevDTO(String brojIndeksa, String ime,
                            String prezime, BigDecimal stanjeRacuna) {
        this.brojIndeksa = brojIndeksa;
        this.ime = ime;
        this.prezime = prezime;
        this.stanjeRacuna = stanjeRacuna;
    }

    public String getBrojIndeksa() {
        return brojIndeksa;
    }

    public void setBrojIndeksa(String brojIndeksa) {
        this.brojIndeksa = brojIndeksa;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public BigDecimal getStanjeRacuna() {
        return stanjeRacuna;
    }

    public void setStanjeRacuna(BigDecimal stanjeRacuna) {
        this.stanjeRacuna = stanjeRacuna;
    }
}