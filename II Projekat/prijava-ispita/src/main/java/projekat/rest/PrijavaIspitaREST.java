package projekat.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import projekat.dto.PrijavaIspitaZahtevDTO;
import projekat.dto.PrijavaIspitaMapper;
import projekat.dto.PrijavljeniStudentDTO;
import projekat.model.PrijavaIspita;
import projekat.service.PrijavaIspitaService;

import java.sql.SQLException;
import java.util.List;

@Path("/prijave")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PrijavaIspitaREST {

    private final PrijavaIspitaService prijavaIspitaService =
            new PrijavaIspitaService();

    // Prijavljuje studenta na ispit.
    @POST
    public Response prijaviIspit(PrijavaIspitaZahtevDTO zahtev) throws SQLException
    {

        if (zahtev == null) {
            throw new IllegalArgumentException("Zahtev nije prosledjen.");
        }

        PrijavaIspita prijava = prijavaIspitaService.prijaviIspit(
                zahtev.getStudentId(),
                zahtev.getIspitId()
        );

        return Response.status(Response.Status.CREATED)
                .entity(PrijavaIspitaMapper.uOdgovorDTO(prijava))
                .build();
    }

    // Odjavljuje ispit i vraca naknadu studentu.
    @DELETE
    @Path("/{studentId}/{ispitId}")
    public Response odjaviIspit(
            @PathParam("studentId") Long studentId,
            @PathParam("ispitId") Long ispitId)
            throws SQLException {

        prijavaIspitaService.odjaviIspit(studentId, ispitId);

        return Response.noContent().build();
    }

    // Rasporedjuje prijavljene studente po salama.
    @POST
    @Path("/raspored/{ispitId}")
    public Response rasporediStudente(
            @PathParam("ispitId") Long ispitId)
            throws SQLException {

        prijavaIspitaService.rasporediStudente(ispitId);

        return Response.noContent().build();
    }

    // Vraca listu prijavljenih studenata za nastavnika.
    @GET
    @Path("/ispit/{ispitId}")
    public List<PrijavljeniStudentDTO> pronadjiPrijavljeneStudente(
            @PathParam("ispitId") Long ispitId)
            throws SQLException {

        return prijavaIspitaService
                .pronadjiPrijavljeneStudente(ispitId)
                .stream()
                .map(PrijavaIspitaMapper::uPrijavljeniStudentDTO)
                .toList();
    }
}