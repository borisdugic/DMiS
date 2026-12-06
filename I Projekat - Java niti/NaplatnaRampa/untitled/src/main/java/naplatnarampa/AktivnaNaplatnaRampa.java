
package naplatnarampa;

// Aktivna naplatna rampa predstavlja rampu koja radi kao posebna nit (Thread).
public class AktivnaNaplatnaRampa extends Thread
{
    private String naziv;

    // Niz naplatnih stanica koje pripadaju rampi.
    private NaplatnaStanica[] stanice;

    // Srednje vreme izmedju dolazaka dva vozila.
    private int tsr;

    // Oznacava da li je rampa trenutno otvorena.
    private boolean otvorena = false;

    // Cenovnik koji trenutno koristi rampa.
    private Cenovnik cenovnik;

    // Konstruktor koji kreira rampu i zadati broj naplatnih stanica.
    public AktivnaNaplatnaRampa(String naziv, int broj, int tsr, NaplatnaStanica ns) {
        this.naziv = naziv;
        this.tsr = tsr;

        // Kreira niz stanica zadate velicine.
        stanice = new NaplatnaStanica[broj];

        // Popunjava niz kopijama prosledjene naplatne stanice.
        for (int i = 0; i < broj; i++)
            stanice[i] = ns.clone();

        // Pokrece nit i izvrsavanje metode run().
        start();
    }

    // Otvara rampu i postavlja novi cenovnik.
    public synchronized void otvori(Cenovnik c)
    {
        cenovnik = c;

        // Prosledjuje novi cenovnik svim naplatnim stanicama.
        for (int i = 0; i < stanice.length; i++)
            stanice[i].setCenovnik(c);

        // Oznacava da je rampa otvorena.
        otvorena = true;

        // Obavestava nit koja ceka da rampa bude otvorena.
        notifyAll();
    }

    // Zatvara rampu.
    public synchronized void zatvori() {
        otvorena = false;

        // Obavestava nit da je doslo do promene stanja rampe.
        notifyAll();
    }

    // Prekida rad niti, odnosno unistava rampu.
    public void unisti() {
        interrupt();
    }

    // Racuna ukupan naplaceni iznos na svim stanicama rampe.
    public int ukupnoNaplaceno() {
        int suma = 0;

        for (int i = 0; i < stanice.length; i++)
            suma += stanice[i].getUkupnoNaplaceno();

        return suma;
    }

    // Vraca tekstualni opis rampe i svih njenih stanica.
    public String toString() {
        StringBuilder s = new StringBuilder();

        // Dodaje naziv rampe i ukupan naplaceni iznos.
        s.append(naziv);
        s.append("(");
        s.append(ukupnoNaplaceno());
        s.append("):");

        // Dodaje opis svake naplatne stanice.
        for (int i = 0; i < stanice.length; i++) {
            s.append(stanice[i]);

            // Dodaje zarez izmedju stanica, osim posle poslednje.
            if (i < stanice.length - 1)
                s.append(",");
        }

        return s.toString();
    }

    // Glavna metoda niti u kojoj se odvija rad naplatne rampe.
    @Override
    public void run() {
        // Nit radi sve dok nije prekinuta.
        while (!interrupted()) {

            synchronized (this) {

                // Ako je rampa zatvorena, nit ceka da se rampa otvori.
                while (!otvorena && !interrupted()) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }

                // Ako je nit prekinuta, zavrsava se njen rad.
                if (interrupted())
                    return;

                // Generise slucajnu kategoriju vozila prema vazecem cenovniku.
                int kat = (int)(Math.random() * cenovnik.brojKategorija());
                Vozilo v = new Vozilo(kat);

                // Bira slucajnu naplatnu stanicu.
                int i = (int)(Math.random() * stanice.length);

                // Pokusava da naplati putarinu za generisano vozilo.
                try {
                    stanice[i].naplati(v);
                } catch (Exception e) {
                    System.out.println(e);
                }
            }

            // Ceka slucajan vremenski interval izmedju dolazaka vozila.
            try {
                sleep((long)(tsr * (0.7 + 0.6 * Math.random())));
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
