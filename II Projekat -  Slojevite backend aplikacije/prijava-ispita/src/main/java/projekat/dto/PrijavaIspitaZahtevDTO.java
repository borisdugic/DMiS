package projekat.dto;

public class PrijavaIspitaZahtevDTO {

    private Long studentId;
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