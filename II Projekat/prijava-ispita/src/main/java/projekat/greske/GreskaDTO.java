package projekat.greske;

public class GreskaDTO {

    private int status;
    private String poruka;

    public GreskaDTO() {
    }

    public GreskaDTO(int status, String poruka) {
        this.status = status;
        this.poruka = poruka;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getPoruka() {
        return poruka;
    }

    public void setPoruka(String poruka) {
        this.poruka = poruka;
    }
}