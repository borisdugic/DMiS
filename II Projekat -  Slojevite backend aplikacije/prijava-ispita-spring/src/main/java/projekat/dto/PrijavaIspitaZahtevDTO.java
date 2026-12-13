package projekat.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class PrijavaIspitaZahtevDTO {

    @NotNull(message = "ID studenta je obavezan.")
    @Positive(message = "ID studenta mora biti pozitivan.")
    private Long studentId;

    @NotNull(message = "ID ispita je obavezan.")
    @Positive(message = "ID ispita mora biti pozitivan.")
    private Long ispitId;

    public PrijavaIspitaZahtevDTO() {
    }

    public PrijavaIspitaZahtevDTO(Long studentId, Long ispitId) {
        this.studentId = studentId;
        this.ispitId = ispitId;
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
}