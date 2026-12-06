package projekat.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import projekat.dto.StudentMapper;
import projekat.dto.StudentZahtevDTO;
import projekat.dto.StudentOdgovorDTO;
import projekat.model.Student;
import projekat.service.StudentService;

import java.sql.SQLException;
import java.util.List;

@Path("/studenti")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentREST {

    private final StudentService studentService = new StudentService();

    // Vraca studenta na osnovu njegovog ID-a.
    @GET
    @Path("/{id}")
    public StudentOdgovorDTO pronadjiPoId(@PathParam("id") Long id) throws SQLException
    {
        Student student = studentService.pronadjiPoId(id);

        if (student == null)
        {
            throw new NotFoundException("Student nije pronadjen.");
        }

        return StudentMapper.uOdgovorDTO(student);
    }

    // Vraca listu studenata uz stranicenje.
    @GET
    public List<StudentOdgovorDTO> pronadjiSve(
            @QueryParam("page") @DefaultValue("0") int stranica,
            @QueryParam("size") @DefaultValue("10") int velicina)
            throws SQLException {

        return studentService.pronadjiSve(stranica, velicina)
                .stream()
                .map(StudentMapper::uOdgovorDTO)
                .toList();
    }

    // Dodaje novog studenta.
    @POST
    public Response dodajStudenta(StudentZahtevDTO zahtev) throws SQLException
    {
        Student student = StudentMapper.uModel(zahtev);
        Long id = studentService.dodajStudenta(student);

        student.setId(id);

        return Response.status(Response.Status.CREATED)
                .entity(StudentMapper.uOdgovorDTO(student))
                .build();
    }

    // Menja podatke postojeceg studenta.
    @PUT
    @Path("/{id}")
    public Response izmeniStudenta(@PathParam("id") Long id, StudentZahtevDTO zahtev) throws SQLException
    {
        Student student = StudentMapper.uModel(zahtev);
        student.setId(id);

        if (!studentService.izmeniStudenta(student))
        {
            throw new NotFoundException("Student nije pronadjen.");
        }

        return Response.noContent().build();
    }

    // Brise studenta na osnovu njegovog ID-a.
    @DELETE
    @Path("/{id}")
    public Response obrisiStudenta(@PathParam("id") Long id) throws SQLException
    {
        if (!studentService.obrisiStudenta(id))
        {
            throw new NotFoundException("Student nije pronadjen.");
        }

        return Response.noContent().build();
    }
}