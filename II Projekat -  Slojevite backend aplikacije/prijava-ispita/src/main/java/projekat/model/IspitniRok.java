package projekat.model;

import java.time.LocalDate;

public class IspitniRok {

    private Long id;
    private String naziv;
    private LocalDate pocetakPrijave;
    private LocalDate krajPrijave;
    private LocalDate pocetakRoka;
    private LocalDate krajRoka;

    public IspitniRok() {
    }

    public IspitniRok(Long id, String naziv, LocalDate pocetakPrijave,
                      LocalDate krajPrijave, LocalDate pocetakRoka,
                      LocalDate krajRoka) {
        this.id = id;
        this.naziv = naziv;
        this.pocetakPrijave = pocetakPrijave;
        this.krajPrijave = krajPrijave;
        this.pocetakRoka = pocetakRoka;
        this.krajRoka = krajRoka;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public LocalDate getPocetakPrijave() {
        return pocetakPrijave;
    }

    public void setPocetakPrijave(LocalDate pocetakPrijave) {
        this.pocetakPrijave = pocetakPrijave;
    }

    public LocalDate getKrajPrijave() {
        return krajPrijave;
    }

    public void setKrajPrijave(LocalDate krajPrijave) {
        this.krajPrijave = krajPrijave;
    }

    public LocalDate getPocetakRoka() {
        return pocetakRoka;
    }

    public void setPocetakRoka(LocalDate pocetakRoka) {
        this.pocetakRoka = pocetakRoka;
    }

    public LocalDate getKrajRoka() {
        return krajRoka;
    }

    public void setKrajRoka(LocalDate krajRoka) {
        this.krajRoka = krajRoka;
    }
}