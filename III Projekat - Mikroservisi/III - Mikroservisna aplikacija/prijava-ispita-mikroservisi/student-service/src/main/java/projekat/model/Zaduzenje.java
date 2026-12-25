package projekat.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "zaduzenje")
public class Zaduzenje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Jedinstveni identifikator operacije naplate.
    @Column(name = "operacija_id", nullable = false,
            unique = true, length = 36)
    private String operacijaId;

    // Identifikator studenta kojem je naplacena naknada.
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // Identifikator ispita za koji je izvrsena naplata.
    @Column(name = "ispit_id", nullable = false)
    private Long ispitId;

    // Iznos naplacene naknade.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal iznos;

    // Datum i vreme izvrsenog zaduzenja.
    @Column(name = "datum_zaduzenja", nullable = false)
    private LocalDateTime datumZaduzenja;

    // Evidencija da li je novac vec vracen studentu.
    @Column(name = "novac_vracen", nullable = false)
    private boolean novacVracen = false;

    public Zaduzenje() {
    }

    public Zaduzenje(Long id, String operacijaId,
                     Long studentId, Long ispitId,
                     BigDecimal iznos,
                     LocalDateTime datumZaduzenja,
                     boolean novacVracen) {

        this.id = id;
        this.operacijaId = operacijaId;
        this.studentId = studentId;
        this.ispitId = ispitId;
        this.iznos = iznos;
        this.datumZaduzenja = datumZaduzenja;
        this.novacVracen = novacVracen;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperacijaId() {
        return operacijaId;
    }

    public void setOperacijaId(String operacijaId) {
        this.operacijaId = operacijaId;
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

    public BigDecimal getIznos() {
        return iznos;
    }

    public void setIznos(BigDecimal iznos) {
        this.iznos = iznos;
    }

    public LocalDateTime getDatumZaduzenja() {
        return datumZaduzenja;
    }

    public void setDatumZaduzenja(LocalDateTime datumZaduzenja) {
        this.datumZaduzenja = datumZaduzenja;
    }

    public boolean isNovacVracen() {
        return novacVracen;
    }

    public void setNovacVracen(boolean novacVracen) {
        this.novacVracen = novacVracen;
    }
}