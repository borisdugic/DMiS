
package naplatnarampa;

// Implementira Cloneable kako bi bilo moguce praviti kopije objekata ove klase.
public class NaplatnaStanica implements Cloneable
{
    // Statička promenljiva koja cuva broj kreiranih naplatnih stanica.
    // Zajednicka je za sve objekte ove klase.
    private static int brId;

    // Jedinstveni identifikator stanice.
    private int id = ++brId;

    // Cenovnik koji se koristi za obracunavanje putarina.
    private Cenovnik cenovnik;

    // Ukupan iznos novca naplacen na ovoj stanici.
    private int naplaceno;

    // Postavlja novi cenovnik za naplatnu stanicu.
    public void setCenovnik(Cenovnik cenovnik)
    {
        // Dodeljuje prosledjeni cenovnik atributu klase.
        this.cenovnik = cenovnik;

        // Ponistava ukupan naplaceni iznos prilikom postavljanja novog cenovnika.
        naplaceno = 0;
    }

    // Pravi kopiju postojece naplatne stanice.
    public NaplatnaStanica clone() {
        try {
            // Poziva clone() metodu roditeljske klase Object.
            // Kreira kopiju trenutnog objekta.
            NaplatnaStanica ns = (NaplatnaStanica)super.clone();

            // Kopiji dodeljuje novi, jedinstveni identifikator.
            ns.id = ++brId;

            // Kod nove stanice ukupan naplaceni iznos se postavlja na 0.
            ns.naplaceno = 0;

            // Vraca napravljenu kopiju stanice.
            return ns;

        } catch (CloneNotSupportedException e) {

            // Ako kopiranje nije moguce, vraca null.
            return null;
        }
    }

    // Naplacuje putarinu za prosledjeno vozilo.
    // Moze da baci izuzetak ako cenovnik nije postavljen
    // ili ako kategorija vozila ne postoji u cenovniku.
    public void naplati(Vozilo vozilo) throws Exception
    {
        // Proverava da li je cenovnik postavljen.
        if(cenovnik == null)

            // Ako cenovnik nije definisan, baca se izuzetak.
            throw new Exception("Naplatna stanica nema cenovnik, trenutno nije definisan");

        // Dohvata kategoriju vozila, pronalazi cenu putarine
        // i dodaje je na ukupan naplaceni iznos.
        naplaceno += cenovnik.cenaPutarine(vozilo.getKategorija());
    }

    // Vraca ukupan iznos naplacen na naplatnoj stanici.
    public int getUkupnoNaplaceno()
    {
        return naplaceno;
    }

    // Vraca tekstualni opis naplatne stanice.
    public String toString() {

        // Format ispisa je: ID(ukupanNaplaceniIznos).
        return id + "(" + naplaceno + ")";
    }
}
