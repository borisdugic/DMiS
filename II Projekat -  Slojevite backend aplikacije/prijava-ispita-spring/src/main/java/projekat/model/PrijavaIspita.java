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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ispit_id", nullable = false)
    private Ispit ispit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_id")
    private Sala sala;

    @Column(name = "datum_prijave", nullable = false)
    private LocalDateTime datumPrijave;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal naknada;

    public PrijavaIspita() {
    }

    public PrijavaIspita(Long id, Student student,
                         Ispit ispit, Sala sala,
                         LocalDateTime datumPrijave,
                         BigDecimal naknada) {
        this.id = id;
        this.student = student;
        this.ispit = ispit;
        this.sala = sala;
        this.datumPrijave = datumPrijave;
        this.naknada = naknada;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Ispit getIspit() {
        return ispit;
    }

    public void setIspit(Ispit ispit) {
        this.ispit = ispit;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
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