package projekat.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ispit")
public class Ispit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String naziv;

    @Column(nullable = false, length = 100)
    private String nastavnik;

    @Column(name = "datum_vreme", nullable = false)
    private LocalDateTime datumVreme;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ispitni_rok_id", nullable = false)
    private IspitniRok ispitniRok;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "ispit_sala",
            joinColumns = @JoinColumn(name = "ispit_id"),
            inverseJoinColumns = @JoinColumn(name = "sala_id")
    )
    private List<Sala> sale = new ArrayList<>();

    @Version
    @Column(nullable = false)
    private Long version;

    public Ispit() {
    }

    public Ispit(Long id, String naziv, String nastavnik,
                 LocalDateTime datumVreme,
                 IspitniRok ispitniRok,
                 List<Sala> sale, Long version) {
        this.id = id;
        this.naziv = naziv;
        this.nastavnik = nastavnik;
        this.datumVreme = datumVreme;
        this.ispitniRok = ispitniRok;
        this.sale = sale;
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

    public IspitniRok getIspitniRok() {
        return ispitniRok;
    }

    public void setIspitniRok(IspitniRok ispitniRok) {
        this.ispitniRok = ispitniRok;
    }

    public List<Sala> getSale() {
        return sale;
    }

    public void setSale(List<Sala> sale) {
        this.sale = sale;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}