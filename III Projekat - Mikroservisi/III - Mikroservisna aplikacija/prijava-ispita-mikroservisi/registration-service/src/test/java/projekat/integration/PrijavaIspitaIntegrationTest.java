package projekat.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import projekat.controller.PrijavaIspitaController;
import projekat.dogadjaj.ObjavljivacDogadjaja;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.dto.StudentOdgovorDTO;
import projekat.dto.ZaduzenjeZahtevDTO;
import projekat.klijenti.IspitKlijent;
import projekat.klijenti.StudentKlijent;
import projekat.model.PrijavaIspita;
import projekat.repository.PrijavaIspitaRepository;
import projekat.service.PrijavaIspitaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PrijavaIspitaController.class)
@Import(PrijavaIspitaService.class)
class PrijavaIspitaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentKlijent studentKlijent;

    @MockitoBean
    private IspitKlijent ispitKlijent;

    @MockitoBean
    private PrijavaIspitaRepository prijavaIspitaRepository;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private ObjavljivacDogadjaja objavljivacDogadjaja;

    // Kreiranje testnih podataka o studentu.
    private StudentOdgovorDTO kreirajStudenta() {

        return new StudentOdgovorDTO(
                1L,
                "358/2026",
                "Marko",
                "Markovic",
                new BigDecimal("10000.00")
        );
    }

    // Kreiranje testnih podataka o ispitu.
    private PodaciZaPrijavuDTO kreirajIspit() {

        return new PodaciZaPrijavuDTO(
                1L,
                "Matematika 1 - 358",
                1L,
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(5),
                LocalDateTime.now().plusDays(10),
                List.of(
                        new PodaciZaPrijavuDTO.SalaDTO(
                                1L, "Sala 1 - 358", 28
                        )
                ),
                28
        );
    }

    // Provera uspesne prijave ispita i zahteva za naplatu.
    @Test
    void testPrijaveIspita() throws Exception {

        when(studentKlijent.pronadjiStudenta(1L))
                .thenReturn(kreirajStudenta());

        when(ispitKlijent.pronadjiPodatkeZaPrijavu(1L))
                .thenReturn(kreirajIspit());

        when(prijavaIspitaRepository
                .findByStudentIdAndIspitId(1L, 1L))
                .thenReturn(Optional.empty());

        when(prijavaIspitaRepository.countByIspitId(1L))
                .thenReturn(0L);

        when(prijavaIspitaRepository
                .saveAndFlush(any(PrijavaIspita.class)))
                .thenAnswer(poziv -> {

                    PrijavaIspita prijava = poziv.getArgument(0);

                    prijava.setId(1L);

                    return prijava;
                });

        mockMvc.perform(post("/api/prijave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": 1,
                                  "ispitId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.ispitId").value(1))
                .andExpect(jsonPath("$.naknada").value(1300));

        verify(studentKlijent).zaduziRacun(
                eq(1L),
                argThat(zahtev ->
                        zahtev.ispitId().equals(1L)
                                && zahtev.iznos().compareTo(
                                new BigDecimal("1300.00")
                        ) == 0)
        );
    }

    // Provera sprecavanja dvostruke prijave ispita.
    @Test
    void testDvostrukePrijave() throws Exception {

        when(studentKlijent.pronadjiStudenta(1L))
                .thenReturn(kreirajStudenta());

        when(ispitKlijent.pronadjiPodatkeZaPrijavu(1L))
                .thenReturn(kreirajIspit());

        when(prijavaIspitaRepository
                .findByStudentIdAndIspitId(1L, 1L))
                .thenReturn(Optional.of(new PrijavaIspita()));

        mockMvc.perform(post("/api/prijave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": 1,
                                  "ispitId": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        verify(studentKlijent, never()).zaduziRacun(
                anyLong(), any(ZaduzenjeZahtevDTO.class)
        );
    }

    // Provera prijave ispita kada je kapacitet popunjen.
    @Test
    void testPopunjenogKapaciteta() throws Exception {

        when(studentKlijent.pronadjiStudenta(1L))
                .thenReturn(kreirajStudenta());

        when(ispitKlijent.pronadjiPodatkeZaPrijavu(1L))
                .thenReturn(kreirajIspit());

        when(prijavaIspitaRepository.countByIspitId(1L))
                .thenReturn(28L);

        mockMvc.perform(post("/api/prijave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": 1,
                                  "ispitId": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Kapacitet ispita je popunjen."));

        verify(studentKlijent, never()).zaduziRacun(
                anyLong(), any(ZaduzenjeZahtevDTO.class)
        );
    }

    // Provera ponasanja kada exam-service nije dostupan.
    @Test
    void testNedostupnogMikroservisa() throws Exception {

        when(studentKlijent.pronadjiStudenta(1L))
                .thenReturn(kreirajStudenta());

        when(ispitKlijent.pronadjiPodatkeZaPrijavu(1L))
                .thenThrow(new ResourceAccessException(
                        "Exam-service nije dostupan."
                ));

        mockMvc.perform(post("/api/prijave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": 1,
                                  "ispitId": 1
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.detail")
                        .value("Zahtevani mikroservis trenutno nije dostupan."));

        verify(studentKlijent, never()).zaduziRacun(
                anyLong(), any(ZaduzenjeZahtevDTO.class)
        );

        verify(prijavaIspitaRepository, never())
                .saveAndFlush(any(PrijavaIspita.class));
    }
}