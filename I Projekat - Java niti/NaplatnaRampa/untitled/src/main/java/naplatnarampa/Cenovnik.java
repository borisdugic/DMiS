
package naplatnarampa;

// Klasa Cenovnik predstavlja cenovnik putarina za razlicite kategorije vozila.
public class Cenovnik
{
    // Niz celobrojnih vrednosti koji cuva cene putarina za svaku kategoriju vozila.
    private int[] putarine;

    // Konstruktor klase koji prima niz putarina prilikom kreiranja objekta.
    public Cenovnik(int[] putarine)
    {
        // Dodeljuje prosledjeni niz atributu klase.
        this.putarine = putarine;
    }

    // Vraca broj kategorija vozila, odnosno duzinu niza putarina.
    public int brojKategorija()
    {
        return putarine.length;
    }

    // I nacin - koriscenje opsteg izuzetka Exception.
    // Vraca cenu putarine za zadatu kategoriju vozila.
//    public int cenaPutarine(int kategorija) throws Exception {
//
//        // Proverava da li je kategorija van dozvoljenih granica niza.
//        // Indeksi niza pocinju od 0, a zavrsavaju se na brojKategorija() - 1.
//        if (kategorija < 0 || kategorija >= brojKategorija())
//
//            // Ako kategorija ne postoji, baca se izuzetak sa odgovarajucom porukom.
//            throw new Exception("Nepostojeca kategorija!");
//
//        // Ako je kategorija ispravna, vraca se cena putarine iz niza.
//        return putarine[kategorija];
//    }

    // II nacin - koriscenje posebne klase izuzetka GKategorija.
    public int cenaPutarine(int kategorija) throws GKategorija {

        // Proverava da li je kategorija van dozvoljenih granica niza.
        if (kategorija < 0 || kategorija >= putarine.length)

            // Ako kategorija ne postoji, baca se poseban izuzetak GKategorija.
            throw new GKategorija();

        // Ako je kategorija ispravna, vraca se cena putarine.
        return putarine[kategorija];
    }
}
