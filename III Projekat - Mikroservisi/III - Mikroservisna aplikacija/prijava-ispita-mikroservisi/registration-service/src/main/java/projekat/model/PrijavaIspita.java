package projekat.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "prijava_ispita",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"student_id", "ispit_id"}
        )
)
public class PrijavaIspita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifikator operacije za povezivanje prijave i naplate.
    @Column(name = "operacija_id", unique = true, length = 36)
    private String operacijaId;

    // Identifikator studenta iz student-service mikroservisa.
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // Identifikator ispita iz exam-service mikroservisa.
    @Column(name = "ispit_id", nullable = false)
    private Long ispitId;

    // Identifikator ispitnog roka za proveru broja prijava.
    @Column(name = "ispitni_rok_id", nullable = false)
    private Long ispitniRokId;

    // Identifikator sale nakon rasporedjivanja studenata.
    @Column(name = "sala_id")
    private Long salaId;

    @Column(name = "datum_prijave", nullable = false)
    private LocalDateTime datumPrijave;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal naknada;

    public PrijavaIspita() {
    }

    public PrijavaIspita(Long id, Long studentId,
                         Long ispitId, Long ispitniRokId,
                         Long salaId, LocalDateTime datumPrijave,
                         BigDecimal naknada) {
        this.id = id;
        this.studentId = studentId;
        this.ispitId = ispitId;
        this.ispitniRokId = ispitniRokId;
        this.salaId = salaId;
        this.datumPrijave = datumPrijave;
        this.naknada = naknada;
    }

    public String getOperacijaId() {
        return operacijaId;
    }

    public void setOperacijaId(String operacijaId) {
        this.operacijaId = operacijaId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getIspitId() {
        return ispitId;
    }

    public void setIspitId(Long ispitId) {
        this.ispitId = ispitId;
    }

    public Long getIspitniRokId() {
        return ispitniRokId;
    }

    public void setIspitniRokId(Long ispitniRokId) {
        this.ispitniRokId = ispitniRokId;
    }

    public Long getSalaId() {
        return salaId;
    }

    public void setSalaId(Long salaId) {
        this.salaId = salaId;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public BigDecimal getNaknada() {
        return naknada;
    }

    public void setNaknada(BigDecimal naknada) {
        this.naknada = naknada;
    }
}