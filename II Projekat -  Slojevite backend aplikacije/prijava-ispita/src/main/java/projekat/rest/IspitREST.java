package projekat.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import projekat.dto.IspitMapper;
import projekat.dto.IspitZahtevDTO;
import projekat.dto.IspitOdgovorDTO;
import projekat.model.Ispit;
import projekat.service.IspitService;

import java.sql.SQLException;
import java.util.List;

@Path("/ispiti")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IspitREST {

    private final IspitService ispitService = new IspitService();

    // Vraca ispit na osnovu njegovog ID-a.
    @GET
    @Path("/{id}")
    public IspitOdgovorDTO pronadjiPoId(@PathParam("id") Long id)
            throws SQLException {

        Ispit ispit = ispitService.pronadjiPoId(id);

        if (ispit == null) {
            throw new NotFoundException("Ispit nije pronadjen.");
        }

        return IspitMapper.uOdgovorDTO(ispit);
    }

    // Vraca listu ispita uz filtriranje po roku i stranicenje.
    @GET
    public List<IspitOdgovorDTO> pronadjiSve(
            @QueryParam("rokId") Long rokId,
            @QueryParam("page") @DefaultValue("0") int stranica,
            @QueryParam("size") @DefaultValue("10") int velicina)
            throws SQLException {

        return ispitService.pronadjiSve(rokId, stranica, velicina)
                .stream()
                .map(IspitMapper::uOdgovorDTO)
                .toList();
    }

    // Dodaje novi ispit.
    @POST
    public Response dodajIspit(IspitZahtevDTO zahtev)
            throws SQLException {

        Ispit ispit = IspitMapper.uModel(zahtev);

        Long id = ispitService.dodajIspit(ispit);

        ispit.setId(id);

        return Response.status(Response.Status.CREATED)
                .entity(IspitMapper.uOdgovorDTO(ispit))
                .build();
    }

    // Menja podatke postojeceg ispita.
    @PUT
    @Path("/{id}")
    public Response izmeniIspit(@PathParam("id") Long id,
                                IspitZahtevDTO zahtev)
            throws SQLException {

        Ispit ispit = IspitMapper.uModel(zahtev);

        ispit.setId(id);

        if (!ispitService.izmeniIspit(ispit)) {
            throw new NotFoundException("Ispit nije pronadjen.");
        }

        return Response.noContent().build();
    }

    // Brise ispit na osnovu njegovog ID-a.
    @DELETE
    @Path("/{id}")
    public Response obrisiIspit(@PathParam("id") Long id)
            throws SQLException {

        if (!ispitService.obrisiIspit(id)) {
            throw new NotFoundException("Ispit nije pronadjen.");
        }

        return Response.noContent().build();
    }
}