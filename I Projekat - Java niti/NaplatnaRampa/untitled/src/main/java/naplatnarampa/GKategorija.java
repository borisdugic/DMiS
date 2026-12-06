
package naplatnarampa;

// Klasa GKategorija predstavlja korisnicki definisan izuzetak.
// Nasledjuje klasu Exception, sto znaci da predstavlja posebnu vrstu greske.
public class GKategorija extends Exception
{
    // Redefinise metodu toString() iz klase Exception.
    // Ova metoda vraca tekstualni opis izuzetka.
    public String toString() {

        // Vraca poruku koja opisuje gresku kada kategorija ne postoji.
        return "Nepostojeca kategorija!";
    }
}
