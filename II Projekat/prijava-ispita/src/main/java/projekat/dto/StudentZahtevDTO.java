package projekat.dto;

import java.math.BigDecimal;

public class StudentZahtevDTO {

    private String brojIndeksa;
    private String ime;
    private String prezime;
    private BigDecimal stanjeRacuna;

    public StudentZahtevDTO() {
    }

    public StudentZahtevDTO(String brojIndeksa, String ime, String prezime, BigDecimal stanjeRacuna)
    {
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