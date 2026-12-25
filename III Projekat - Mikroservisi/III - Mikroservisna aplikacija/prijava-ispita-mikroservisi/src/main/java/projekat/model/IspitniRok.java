package projekat.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "ispitni_rok")
public class IspitniRok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String naziv;

    @Column(name = "pocetak_prijave", nullable = false)
    private LocalDate pocetakPrijave;

    @Column(name = "kraj_prijave", nullable = false)
    private LocalDate krajPrijave;

    @Column(name = "pocetak_roka", nullable = false)
    private LocalDate pocetakRoka;

    @Column(name = "kraj_roka", nullable = false)
    private LocalDate krajRoka;

    public IspitniRok() {
    }

    public IspitniRok(Long id, String naziv,
                      LocalDate pocetakPrijave,
                      LocalDate krajPrijave,
                      LocalDate pocetakRoka,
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