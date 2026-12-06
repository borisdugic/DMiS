package projekat.service;

import projekat.baza.Konekcija;
import projekat.dao.IspitDAO;
import projekat.dao.IspitniRokDAO;
import projekat.model.Ispit;
import projekat.model.IspitniRok;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class IspitService {

    private final IspitDAO ispitDAO = new IspitDAO();
    private final IspitniRokDAO ispitniRokDAO = new IspitniRokDAO();

    // Pronalazi ispit na osnovu njegovog ID-a.
    public Ispit pronadjiPoId(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID ispita nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                Ispit ispit = ispitDAO.pronadjiPoId(konekcija, id);

                konekcija.commit();

                return ispit;

            } catch (SQLException | RuntimeException e) {
                konekcija.rollback();
                throw e;
            }
        }
    }

    // Vraca listu ispita uz filtriranje po roku i stranicenje.
    public List<Ispit> pronadjiSve(Long rokId, int stranica, int velicina) throws SQLException {

        if (stranica < 0 || velicina <= 0) {
            throw new IllegalArgumentException(
                    "Parametri stranicenja nisu ispravni.");
        }

        if (rokId != null && rokId <= 0) {
            throw new IllegalArgumentException(
                    "ID ispitnog roka nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                List<Ispit> ispiti;

                if (rokId == null) {
                    ispiti = ispitDAO.pronadjiSve(
                            konekcija, stranica, velicina);
                } else {
                    if (ispitniRokDAO.pronadjiPoId(konekcija, rokId) == null) {
                        throw new IllegalArgumentException(
                                "Ispitni rok ne postoji.");
                    }

                    ispiti = ispitDAO.pronadjiPoRoku(
                            konekcija, rokId, stranica, velicina);
                }

                konekcija.commit();

                return ispiti;

            } catch (SQLException | RuntimeException e) {
                konekcija.rollback();
                throw e;
            }
        }
    }

    // Dodaje novi ispit.
    public Long dodajIspit(Ispit ispit) throws SQLException {

        validirajIspit(ispit);

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                proveriIspitniRok(konekcija, ispit);

                Long id = ispitDAO.dodajIspit(konekcija, ispit);

                konekcija.commit();

                return id;

            } catch (SQLException | RuntimeException e) {
                konekcija.rollback();
                throw e;
            }
        }
    }

    // Menjanje podatka postojeceg ispita.
    public boolean izmeniIspit(Ispit ispit) throws SQLException {

        validirajIspit(ispit);

        if (ispit.getId() == null || ispit.getId() <= 0) {
            throw new IllegalArgumentException("ID ispita nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                proveriIspitniRok(konekcija, ispit);

                boolean izmenjen = ispitDAO.izmeniIspit(konekcija, ispit);

                konekcija.commit();

                return izmenjen;

            } catch (SQLException | RuntimeException e) {
                konekcija.rollback();
                throw e;
            }
        }
    }

    // Brise ispit na osnovu njegovog ID-a.
    public boolean obrisiIspit(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID ispita nije ispravan.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                boolean obrisan = ispitDAO.obrisiIspit(konekcija, id);

                konekcija.commit();

                return obrisan;

            } catch (SQLException | RuntimeException e) {
                konekcija.rollback();
                throw e;
            }
        }
    }

    // Proverava ispravnost podataka ispita.
    private void validirajIspit(Ispit ispit) {

        if (ispit == null) {
            throw new IllegalArgumentException("Ispit nije prosledjen.");
        }

        if (ispit.getNaziv() == null || ispit.getNaziv().isBlank()) {
            throw new IllegalArgumentException("Naziv ispita je obavezan.");
        }

        if (ispit.getNaziv().length() > 100) {
            throw new IllegalArgumentException("Naziv ispita je predugacak.");
        }

        if (ispit.getNastavnik() == null || ispit.getNastavnik().isBlank()) {
            throw new IllegalArgumentException("Nastavnik je obavezan.");
        }

        if (ispit.getNastavnik().length() > 100) {
            throw new IllegalArgumentException("Ime nastavnika je predugacko.");
        }

        if (ispit.getDatumVreme() == null) {
            throw new IllegalArgumentException(
                    "Datum i vreme ispita su obavezni.");
        }

        if (ispit.getIspitniRokId() == null || ispit.getIspitniRokId() <= 0) {
            throw new IllegalArgumentException(
                    "ID ispitnog roka nije ispravan.");
        }
    }

    // Proverava postojanje roka i datum odrzavanja ispita.
    private void proveriIspitniRok(Connection konekcija, Ispit ispit) throws SQLException {

        IspitniRok rok = ispitniRokDAO.pronadjiPoId(
                konekcija, ispit.getIspitniRokId());

        if (rok == null) {
            throw new IllegalArgumentException("Ispitni rok ne postoji.");
        }

        if (ispit.getDatumVreme().toLocalDate().isBefore(rok.getPocetakRoka())
                || ispit.getDatumVreme().toLocalDate().isAfter(rok.getKrajRoka())) {

            throw new IllegalArgumentException(
                    "Datum ispita mora biti unutar ispitnog roka.");
        }
    }
}