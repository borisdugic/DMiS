package projekat.dto;

import java.time.LocalDateTime;

public class PrijavljeniStudentDTO {

    private String brojIndeksa;
    private String ime;
    private String prezime;
    private LocalDateTime datumPrijave;
    private String nazivSale;

    public PrijavljeniStudentDTO() {
    }

    public PrijavljeniStudentDTO(String brojIndeksa, String ime,
                                 String prezime,
                                 LocalDateTime datumPrijave,
                                 String nazivSale) {
        this.brojIndeksa = brojIndeksa;
        this.ime = ime;
        this.prezime = prezime;
        this.datumPrijave = datumPrijave;
        this.nazivSale = nazivSale;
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

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public String getNazivSale() {
        return nazivSale;
    }

    public void setNazivSale(String nazivSale) {
        this.nazivSale = nazivSale;
    }
}