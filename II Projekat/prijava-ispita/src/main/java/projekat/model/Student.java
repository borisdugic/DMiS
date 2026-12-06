package projekat.model;

import java.math.BigDecimal;

public class Student {

    private Long id;
    private String brojIndeksa;
    private String ime;
    private String prezime;
    private BigDecimal stanjeRacuna;
    private Long version;

    //Kontruktor
    public Student(Long id, String brojIndeksa, String ime, String prezime, BigDecimal stanjeRacuna, Long version)
    {
        this.id = id;
        this.brojIndeksa = brojIndeksa;
        this.ime = ime;
        this.prezime = prezime;
        this.stanjeRacuna = stanjeRacuna;
        this.version = version;
    }
    //Prazan konstruktor
    public Student()
    {

    }
    // Getteri i setteri
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}