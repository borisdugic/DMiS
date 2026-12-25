package projekat.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "raspored",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"student_id", "ispit_id"}
        )
)
public class Raspored {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifikator prijave iz registration-service mikroservisa.
    @Column(name = "prijava_id", nullable = false, unique = true)
    private Long prijavaId;

    // Identifikator studenta iz student-service mikroservisa.
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // Identifikator ispita.
    @Column(name = "ispit_id", nullable = false)
    private Long ispitId;

    // Identifikator sale u kojoj student polaze ispit.
    @Column(name = "sala_id", nullable = false)
    private Long salaId;

    public Raspored() {
    }

    public Raspored(Long id, Long prijavaId,
                    Long studentId, Long ispitId,
                    Long salaId) {

        this.id = id;
        this.prijavaId = prijavaId;
        this.studentId = studentId;
        this.ispitId = ispitId;
        this.salaId = salaId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPrijavaId() {
        return prijavaId;
    }

    public void setPrijavaId(Long prijavaId) {
        this.prijavaId = prijavaId;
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

    public Long getSalaId() {
        return salaId;
    }

    public void setSalaId(Long salaId) {
        this.salaId = salaId;
    }
}