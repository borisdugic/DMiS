package projekat.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PrijavaIspitaOdgovorDTO {

    private Long id;
    private Long studentId;
    private Long ispitId;
    private Long salaId;
    private LocalDateTime datumPrijave;
    private BigDecimal naknada;

    public PrijavaIspitaOdgovorDTO() {
    }

    public PrijavaIspitaOdgovorDTO(Long id, Long studentId,
                                   Long ispitId, Long salaId,
                                   LocalDateTime datumPrijave,
                                   BigDecimal naknada) {
        this.id = id;
        this.studentId = studentId;
        this.ispitId = ispitId;
        this.salaId = salaId;
        this.datumPrijave = datumPrijave;
        this.naknada = naknada;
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