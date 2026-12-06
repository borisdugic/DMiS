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
    //geter
    public String getIme() {
        return ime;
    }
    //seter
    public void setIme(String ime) {
        this.ime = ime;
    }
}