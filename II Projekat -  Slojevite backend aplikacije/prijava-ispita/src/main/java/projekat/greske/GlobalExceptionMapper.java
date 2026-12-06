package projekat.greske;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.sql.SQLException;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    // Pretvara izuzetke u odgovarajuce HTTP odgovore.
    @Override
    public Response toResponse(Exception izuzetak) {

        if (izuzetak instanceof IllegalArgumentException) {
            return kreirajOdgovor(400, izuzetak.getMessage());
        }

        if (izuzetak instanceof WebApplicationException webIzuzetak) {
            return kreirajOdgovor(
                    webIzuzetak.getResponse().getStatus(),
                    webIzuzetak.getMessage()
            );
        }

        if (izuzetak instanceof SQLException sqlIzuzetak) {

            if (sqlIzuzetak.getErrorCode() == 1062) {
                return kreirajOdgovor(409, "Podatak vec postoji.");
            }

            if (sqlIzuzetak.getErrorCode() == 1451) {
                return kreirajOdgovor(409,
                        "Brisanje nije moguce zbog povezanih podataka.");
            }

            if (sqlIzuzetak.getErrorCode() == 1452) {
                return kreirajOdgovor(409,
                        "Povezani podatak ne postoji.");
            }
        }

        izuzetak.printStackTrace();

        return kreirajOdgovor(500, "Interna greska servera.");
    }

    // Kreira HTTP odgovor sa greskom u JSON formatu.
    private Response kreirajOdgovor(int status, String poruka) {

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new GreskaDTO(status, poruka))
                .build();
    }
}