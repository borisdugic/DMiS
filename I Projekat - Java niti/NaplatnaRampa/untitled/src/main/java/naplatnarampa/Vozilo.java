package naplatnarampa;

// Klasa Vozilo implementira interfejs Kategorizovano.
// To znaci da vozilo mora da ima metodu za dohvatanje kategorije.
public class Vozilo implements Kategorizovano
{
    // Privatni atribut koji cuva kategoriju kojoj vozilo pripada.
    private int kategorija;

    // Konstruktor koji prima kategoriju vozila prilikom kreiranja objekta.
    public Vozilo(int kategorija)
    {
        // Dodeljuje prosledjenu kategoriju atributu klase.
        this.kategorija = kategorija;
    }

    // Implementacija metode iz interfejsa Kategorizovano.
    // Vraca celobrojnu vrednost kategorije vozila.
    public int getKategorija()
    {
        return kategorija;
    }
}
