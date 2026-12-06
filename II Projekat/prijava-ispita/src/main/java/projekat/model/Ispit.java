package projekat.model;

import java.time.LocalDateTime;

public class Ispit {

    private Long id;
    private String naziv;
    private String nastavnik;
    private LocalDateTime datumVreme;
    private Long ispitniRokId;
    private Long version;

    public Ispit() {
    }

    public Ispit(Long id, String naziv, String nastavnik,
                 LocalDateTime datumVreme, Long ispitniRokId,
                 Long version) {
        this.id = id;
        this.naziv = naziv;
        this.nastavnik = nastavnik;
        this.datumVreme = datumVreme;
        this.ispitniRokId = ispitniRokId;
        this.version = version;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}