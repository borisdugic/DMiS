package projekat.service;

import projekat.baza.Konekcija;
import projekat.dao.StudentDAO;
import projekat.dao.IspitDAO;
import projekat.dao.IspitniRokDAO;
import projekat.dao.SalaDAO;
import projekat.dao.PrijavaIspitaDAO;
import projekat.model.Student;
import projekat.model.Ispit;
import projekat.model.IspitniRok;
import projekat.model.Sala;
import projekat.model.PrijavaIspita;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ClientErrorException;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;
import projekat.model.PrijavljeniStudent;

public class PrijavaIspitaService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final IspitDAO ispitDAO = new IspitDAO();
    private final IspitniRokDAO ispitniRokDAO = new IspitniRokDAO();
    private final SalaDAO salaDAO = new SalaDAO();
    private final PrijavaIspitaDAO prijavaIspitaDAO = new PrijavaIspitaDAO();

    // Prijavljuje studenta na ispit uz optimisticko zakljucavanje.
    public PrijavaIspita prijaviIspit(Long studentId, Long ispitId)
            throws SQLException {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("ID studenta nije ispravan.");
        }

        if (ispitId == null || ispitId <= 0) {
            throw new IllegalArgumentException("ID ispita nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {

                // 1. Provera da li student postoji.
                Student student = studentDAO.pronadjiPoId(
                        konekcija, studentId);

                if (student == null) {
                    throw new NotFoundException("Student nije pronadjen.");
                }

                // 2. Provera da li ispit postoji.
                Ispit ispit = ispitDAO.pronadjiPoId(
                        konekcija, ispitId);

                if (ispit == null) {
                    throw new NotFoundException("Ispit nije pronadjen.");
                }

                // 3. Provera da li je trenutno dozvoljena prijava ispita.
                IspitniRok rok = ispitniRokDAO.pronadjiPoId(
                        konekcija, ispit.getIspitniRokId());

                LocalDate danas = LocalDate.now();

                if (danas.isBefore(rok.getPocetakPrijave())
                        || danas.isAfter(rok.getKrajPrijave())) {

                    throw new ClientErrorException(
                            "Prijavljivanje ispita trenutno nije dozvoljeno.", 409);
                }

                // 4. Provera da li je student vec prijavio isti ispit.
                if (prijavaIspitaDAO.pronadjiPrijavu(
                        konekcija, studentId, ispitId) != null) {

                    throw new ClientErrorException(
                            "Student je vec prijavio ovaj ispit.", 409);
                }

                // 5. Provera maksimalnog broja prijavljenih ispita u roku.
                int brojPrijava = prijavaIspitaDAO.prebrojPrijavePoStudentuIRoku(
                        konekcija, studentId, rok.getId());

                if (brojPrijava >= PoslovnaPravila.MAKSIMALAN_BROJ_PRIJAVA) {
                    throw new ClientErrorException(
                            "Dostignut je maksimalan broj prijavljenih ispita.", 409);
                }

                // 6. Provera da li student ima dovoljno sredstava na racunu.
                if (student.getStanjeRacuna().compareTo(
                        PoslovnaPravila.NAKNADA) < 0) {

                    throw new ClientErrorException(
                            "Student nema dovoljno sredstava na racunu.", 409);
                }

                // 7. Provera da li ima slobodnih mesta na ispitu.
                List<Sala> sale = salaDAO.pronadjiPoIspitu(
                        konekcija, ispitId);

                int kapacitet = 0;

                for (Sala sala : sale) {
                    kapacitet += sala.getKapacitet();
                }

                int brojPrijavljenih = prijavaIspitaDAO.prebrojPrijavePoIspitu(
                        konekcija, ispitId);

                if (brojPrijavljenih >= kapacitet) {
                    throw new ClientErrorException(
                            "Kapacitet ispita je popunjen.", 409);
                }

                // 8. Naplata naknade uz proveru verzije studenta.
                BigDecimal novoStanje = student.getStanjeRacuna()
                        .subtract(PoslovnaPravila.NAKNADA);

                if (!studentDAO.azurirajStanjeRacunaSaVerzijom(
                        konekcija, studentId, novoStanje, student.getVersion())) {

                    throw new ClientErrorException(
                            "Verzija studenta je promenjena. Pokusajte ponovo.", 409);
                }

                // 9. Provera i povecavanje verzije ispita.
                if (!ispitDAO.azurirajVerziju(
                        konekcija, ispitId, ispit.getVersion())) {

                    throw new ClientErrorException(
                            "Verzija ispita je promenjena. Pokusajte ponovo.", 409);
                }

                // 10. Evidentiranje prijave ispita.
                PrijavaIspita prijava = new PrijavaIspita();

                prijava.setStudentId(studentId);
                prijava.setIspitId(ispitId);
                prijava.setSalaId(null);
                prijava.setDatumPrijave(LocalDateTime.now());
                prijava.setNaknada(PoslovnaPravila.NAKNADA);

                Long id = prijavaIspitaDAO.dodajPrijavu(
                        konekcija, prijava);

                prijava.setId(id);

                konekcija.commit();

                return prijava;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }


//    // Prijavljuje studenta na ispit bez zastite od konkurentnosti.
//    public PrijavaIspita prijaviIspit(Long studentId, Long ispitId) throws SQLException {
//
//        if (studentId == null || studentId <= 0) {
//            throw new IllegalArgumentException(
//                    "ID studenta nije ispravan.");
//        }
//
//        if (ispitId == null || ispitId <= 0) {
//            throw new IllegalArgumentException(
//                    "ID ispita nije ispravan.");
//        }
//
//        try (Connection konekcija = Konekcija.otvoriKonekciju()) {
//
//            konekcija.setAutoCommit(false);
//
//            try {
//
//                // 1. Provera da li student postoji.
//                //Student student = studentDAO.pronadjiPoId(konekcija, studentId);
//
//                // Prijavljuje studenta na ispit uz pesimisticko zakljucavanje.
//                Student student = studentDAO.pronadjiPoIdSaZakljucavanjem(konekcija, studentId);
//
//                if (student == null) {
//                    throw new NotFoundException(
//                            "Student nije pronadjen.");
//                }
//
//                // 2. Provera da li ispit postoji.
//                //Ispit ispit = ispitDAO.pronadjiPoId(konekcija, ispitId);
//
//                // Prijavljuje studenta na ispit uz pesimisticko zakljucavanje.
//                Ispit ispit = ispitDAO.pronadjiPoIdSaZakljucavanjem(konekcija, ispitId);
//
//                if (ispit == null) {
//                    throw new NotFoundException(
//                            "Ispit nije pronadjen.");
//                }
//
//                // 3. Provera da li je trenutno dozvoljena prijava ispita.
//                IspitniRok rok = ispitniRokDAO.pronadjiPoId(konekcija, ispit.getIspitniRokId());
//
//                LocalDate danas = LocalDate.now();
//
//                if (danas.isBefore(rok.getPocetakPrijave()) || danas.isAfter(rok.getKrajPrijave())) {
//
//                    throw new ClientErrorException(
//                            "Prijavljivanje ispita trenutno nije dozvoljeno.", 409);
//                }
//
//                // 4. Provera da li je student vec prijavio isti ispit.
//                if (prijavaIspitaDAO.pronadjiPrijavu(konekcija, studentId, ispitId) != null) {
//
//                    throw new ClientErrorException(
//                            "Student je vec prijavio ovaj ispit.", 409);
//                }
//
//                // 5. Provera maksimalnog broja prijavljenih ispita u roku.
//                int brojPrijava =
//                        prijavaIspitaDAO.prebrojPrijavePoStudentuIRoku(konekcija, studentId, rok.getId());
//
//                if (brojPrijava >= PoslovnaPravila.MAKSIMALAN_BROJ_PRIJAVA) {
//
//                    throw new ClientErrorException("Dostignut je maksimalan broj prijavljenih ispita.", 409);
//                }
//
//                // 6. Provera da li student ima dovoljno sredstava na racunu.
//                if (student.getStanjeRacuna().compareTo(PoslovnaPravila.NAKNADA) < 0) {
//
//                    throw new ClientErrorException("Student nema dovoljno sredstava na racunu.", 409);
//                }
//
//                // 7. Provera da li ima slobodnih mesta na ispitu.
//                List<Sala> sale = salaDAO.pronadjiPoIspitu(konekcija, ispitId);
//
//                int kapacitet = 0;
//
//                for (Sala sala : sale) {
//                    kapacitet += sala.getKapacitet();
//                }
//
//                int brojPrijavljenih = prijavaIspitaDAO.prebrojPrijavePoIspitu(konekcija, ispitId);
//
//                if (brojPrijavljenih >= kapacitet) {
//
//                    throw new ClientErrorException("Kapacitet ispita je popunjen.", 409);
//                }
//
//                PrijavaIspita prijava = new PrijavaIspita();
//
//                prijava.setStudentId(studentId);
//                prijava.setIspitId(ispitId);
//                prijava.setSalaId(null);
//                prijava.setDatumPrijave(LocalDateTime.now());
//                prijava.setNaknada(PoslovnaPravila.NAKNADA);
//
//                Long id = prijavaIspitaDAO.dodajPrijavu(konekcija, prijava);
//
//                prijava.setId(id);
//
//                // 8. Naplata naknade za prijavu ispita.
//                BigDecimal novoStanje = student.getStanjeRacuna().subtract(PoslovnaPravila.NAKNADA);
//
//                if (!studentDAO.azurirajStanjeRacuna(konekcija, studentId, novoStanje)) {
//                    throw new SQLException("Azuriranje stanja racuna nije uspelo.");
//                }
//
//                konekcija.commit();
//
//                return prijava;
//
//            } catch (SQLException | RuntimeException e) {
//
//                konekcija.rollback();
//                throw e;
//            }
//        }
//    }
//    // Odjavljuje ispit i vraca naknadu na racun studenta.
//    public void odjaviIspit(Long studentId, Long ispitId) throws SQLException {
//
//        if (studentId == null || studentId <= 0) {
//            throw new IllegalArgumentException(
//                    "ID studenta nije ispravan.");
//        }
//
//        if (ispitId == null || ispitId <= 0) {
//            throw new IllegalArgumentException(
//                    "ID ispita nije ispravan.");
//        }
//
//        try (Connection konekcija = Konekcija.otvoriKonekciju()) {
//
//            konekcija.setAutoCommit(false);
//
//            try {
//
//                // 1. Provera da li student postoji.
//               // Student student = studentDAO.pronadjiPoId(konekcija, studentId);
//                // 1. Provera postojanja i zakljucavanje studenta.
//                Student student = studentDAO.pronadjiPoIdSaZakljucavanjem(konekcija, studentId);
//
//                if (student == null) {
//                    throw new NotFoundException("Student nije pronadjen.");
//                }
//
//                // 2. Provera da li ispit postoji.
//                //Ispit ispit = ispitDAO.pronadjiPoId(konekcija, ispitId);
//
//                // 2. Provera postojanja i zakljucavanje ispita.
//                Ispit ispit = ispitDAO.pronadjiPoIdSaZakljucavanjem(konekcija, ispitId);
//
//                if (ispit == null) {
//                    throw new NotFoundException("Ispit nije pronadjen.");
//                }
//
//                // 3. Provera da li je student prijavio ispit.
//                PrijavaIspita prijava = prijavaIspitaDAO.pronadjiPrijavu(konekcija, studentId, ispitId);
//
//                if (prijava == null) {
//                    throw new NotFoundException("Prijava ispita nije pronadjena.");
//                }
//
//                // 4. Provera da li je odjava ispita jos uvek dozvoljena.
//                LocalDate poslednjiDanOdjave = ispit.getDatumVreme()
//                        .toLocalDate()
//                        .minusDays(PoslovnaPravila.ROK_ZA_ODJAVU);
//
//                if (LocalDate.now().isAfter(poslednjiDanOdjave)) {
//
//                    throw new ClientErrorException("Rok za odjavu ispita je istekao.", 409);
//                }
//
//                // 5. Brisanje postojece prijave ispita.
//                if (!prijavaIspitaDAO.obrisiPrijavu(konekcija, prijava.getId())) {
//
//                    throw new ClientErrorException(
//                            "Prijava ispita vise ne postoji.", 409);
//                }
//
//                // 6. Povracaj naknade na racun studenta.
//                BigDecimal novoStanje = student.getStanjeRacuna().add(prijava.getNaknada());
//
//                if (!studentDAO.azurirajStanjeRacuna(konekcija, studentId, novoStanje)) {
//
//                    throw new SQLException("Povracaj naknade nije uspeo.");
//                }
//
//                konekcija.commit();
//
//            } catch (SQLException | RuntimeException e) {
//                konekcija.rollback();
//                throw e;
//            }
//        }
//    }
// Odjavljuje ispit i vraca naknadu uz optimisticko zakljucavanje.
public void odjaviIspit(Long studentId, Long ispitId)
        throws SQLException {

    if (studentId == null || studentId <= 0) {
        throw new IllegalArgumentException("ID studenta nije ispravan.");
    }

    if (ispitId == null || ispitId <= 0) {
        throw new IllegalArgumentException("ID ispita nije ispravan.");
    }

    try (Connection konekcija = Konekcija.otvoriKonekciju()) {

        konekcija.setAutoCommit(false);

        try {

            // 1. Provera da li student postoji.
            Student student = studentDAO.pronadjiPoId(
                    konekcija, studentId);

            if (student == null) {
                throw new NotFoundException("Student nije pronadjen.");
            }

            // 2. Provera da li ispit postoji.
            Ispit ispit = ispitDAO.pronadjiPoId(
                    konekcija, ispitId);

            if (ispit == null) {
                throw new NotFoundException("Ispit nije pronadjen.");
            }

            // 3. Provera da li je student prijavio ispit.
            PrijavaIspita prijava = prijavaIspitaDAO.pronadjiPrijavu(
                    konekcija, studentId, ispitId);

            if (prijava == null) {
                throw new NotFoundException(
                        "Prijava ispita nije pronadjena.");
            }

            // 4. Provera da li je odjava ispita jos uvek dozvoljena.
            LocalDate poslednjiDanOdjave = ispit.getDatumVreme()
                    .toLocalDate()
                    .minusDays(PoslovnaPravila.ROK_ZA_ODJAVU);

            if (LocalDate.now().isAfter(poslednjiDanOdjave)) {

                throw new ClientErrorException(
                        "Rok za odjavu ispita je istekao.", 409);
            }

            // 5. Povracaj naknade uz proveru verzije studenta.
            BigDecimal novoStanje = student.getStanjeRacuna()
                    .add(prijava.getNaknada());

            if (!studentDAO.azurirajStanjeRacunaSaVerzijom(
                    konekcija, studentId, novoStanje, student.getVersion())) {

                throw new ClientErrorException(
                        "Verzija studenta je promenjena. Pokusajte ponovo.", 409);
            }

            // 6. Provera i povecavanje verzije ispita.
            if (!ispitDAO.azurirajVerziju(
                    konekcija, ispitId, ispit.getVersion())) {

                throw new ClientErrorException(
                        "Verzija ispita je promenjena. Pokusajte ponovo.", 409);
            }

            // 7. Brisanje postojece prijave ispita.
            if (!prijavaIspitaDAO.obrisiPrijavu(
                    konekcija, prijava.getId())) {

                throw new ClientErrorException(
                        "Prijava ispita vise ne postoji.", 409);
            }

            konekcija.commit();

        } catch (SQLException | RuntimeException e) {

            konekcija.rollback();

            throw e;
        }
    }
}
    // Rasporedjuje studente po salama uz optimisticko zakljucavanje.
    public void rasporediStudente(Long ispitId) throws SQLException {

        if (ispitId == null || ispitId <= 0) {
            throw new IllegalArgumentException("ID ispita nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {

                // 1. Provera da li ispit postoji.
                Ispit ispit = ispitDAO.pronadjiPoId(
                        konekcija, ispitId);

                if (ispit == null) {
                    throw new NotFoundException("Ispit nije pronadjen.");
                }

                // 2. Pronalazenje sala dodeljenih ispitu.
                List<Sala> sale = salaDAO.pronadjiPoIspitu(
                        konekcija, ispitId);

                if (sale.isEmpty()) {
                    throw new ClientErrorException(
                            "Ispitu nisu dodeljene sale.", 409);
                }

                // 3. Pronalazenje svih prijava ispita.
                List<PrijavaIspita> prijave = prijavaIspitaDAO.pronadjiPoIspitu(
                        konekcija, ispitId);

                // 4. Provera ukupnog kapaciteta sala.
                int kapacitet = 0;

                for (Sala sala : sale) {
                    kapacitet += sala.getKapacitet();
                }

                if (prijave.size() > kapacitet) {
                    throw new ClientErrorException(
                            "Broj prijava premasuje kapacitet ispita.", 409);
                }

                // 5. Provera i povecavanje verzije ispita.
                if (!ispitDAO.azurirajVerziju(
                        konekcija, ispitId, ispit.getVersion())) {

                    throw new ClientErrorException(
                            "Verzija ispita je promenjena. Pokusajte ponovo.", 409);
                }

                // 6. Rasporedjivanje studenata po salama.
                int indeksPrijave = 0;

                for (Sala sala : sale) {

                    for (int i = 0; i < sala.getKapacitet()
                            && indeksPrijave < prijave.size(); i++) {

                        PrijavaIspita prijava = prijave.get(indeksPrijave);

                        if (!prijavaIspitaDAO.dodeliSalu(
                                konekcija, prijava.getId(), sala.getId())) {

                            throw new SQLException(
                                    "Dodeljivanje sale nije uspelo.");
                        }

                        indeksPrijave++;
                    }
                }

                konekcija.commit();

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }
//    // Rasporedjuje prijavljene studente po salama ispita.
//    public void rasporediStudente(Long ispitId) throws SQLException {
//
//        if (ispitId == null || ispitId <= 0) {
//            throw new IllegalArgumentException(
//                    "ID ispita nije ispravan.");
//        }
//
//        try (Connection konekcija = Konekcija.otvoriKonekciju()) {
//
//            konekcija.setAutoCommit(false);
//
//            try {
//
//                // 1. Provera da li ispit postoji.
//                //Ispit ispit = ispitDAO.pronadjiPoId(konekcija, ispitId);
//
//                // 1. Provera postojanja i zakljucavanje ispita.
//                Ispit ispit = ispitDAO.pronadjiPoIdSaZakljucavanjem(konekcija, ispitId);
//
//                if (ispit == null) {
//                    throw new NotFoundException("Ispit nije pronadjen.");
//                }
//
//                // 2. Ucitavanje sala dodeljenih ispitu.
//                List<Sala> sale = salaDAO.pronadjiPoIspitu(konekcija, ispitId);
//
//                if (sale.isEmpty()) {
//                    throw new ClientErrorException("Ispitu nisu dodeljene sale.", 409);
//                }
//
//                // 3. Ucitavanje svih prijava za ispit.
//                List<PrijavaIspita> prijave = prijavaIspitaDAO.pronadjiPoIspitu(konekcija, ispitId);
//
//                // 4. Izracunavanje ukupnog kapaciteta ispita.
//                int kapacitet = 0;
//
//                for (Sala sala : sale) {
//                    kapacitet += sala.getKapacitet();
//                }
//
//                // 5. Provera da li ima dovoljno mesta za sve studente.
//                if (prijave.size() > kapacitet) {
//
//                    throw new ClientErrorException("Nema dovoljno mesta za sve prijavljene studente.", 409);
//                }
//
//                // 6. Rasporedjivanje studenata po salama.
//                int indeksPrijave = 0;
//
//                for (Sala sala : sale) {
//
//                    for (int i = 0; i < sala.getKapacitet()
//                            && indeksPrijave < prijave.size(); i++) {
//
//                        PrijavaIspita prijava =
//                                prijave.get(indeksPrijave);
//
//                        if (!prijavaIspitaDAO.dodeliSalu(konekcija, prijava.getId(), sala.getId())) {
//
//                            throw new SQLException("Dodeljivanje sale nije uspelo.");
//                        }
//
//                        indeksPrijave++;
//                    }
//                }
//
//                konekcija.commit();
//
//            } catch (SQLException | RuntimeException e) {
//
//                konekcija.rollback();
//                throw e;
//            }
//        }
//    }
    // Vraca listu prijavljenih studenata za nastavnika.
    public List<PrijavljeniStudent> pronadjiPrijavljeneStudente(Long ispitId) throws SQLException {

        if (ispitId == null || ispitId <= 0) {
            throw new IllegalArgumentException(
                    "ID ispita nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {

                // 1. Provera da li ispit postoji.
                Ispit ispit = ispitDAO.pronadjiPoId(
                        konekcija, ispitId);

                if (ispit == null) {
                    throw new NotFoundException(
                            "Ispit nije pronadjen.");
                }

                // 2. Ucitavanje liste prijavljenih studenata.
                List<PrijavljeniStudent> studenti =
                        prijavaIspitaDAO.pronadjiPrijavljeneStudente(
                                konekcija, ispitId);

                konekcija.commit();

                return studenti;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();
                throw e;
            }
        }
    }
}