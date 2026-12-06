
package rs.raf.pds;

// Uvozimo LongAdder, ugrađenu Java klasu koja omogućava
// bezbedno sabiranje i oduzimanje kada više niti menja isti brojač.
import java.util.concurrent.atomic.LongAdder;

// Klasa CounterAdder implementira Runnable interfejs.
// To znači da objekti ove klase mogu predstavljati zadatke
// koje izvršavaju niti, preko metode run().
public class CounterAdder implements Runnable
{
    // Referenca na zajednički objekat Cell koji čuva vrednost brojača.
    // Obe niti će koristiti isti Cell objekat.
    private Cell cell;

    // Vrednost za koju nit menja brojač.
    // delta = 1  -> povećavanje brojača
    // delta = -1 -> smanjivanje brojača
    private int delta;

    // Broj ponavljanja operacije sabiranja ili oduzimanja.
    private int maxTicks;

    // Konstruktor klase CounterAdder.
    // Prima zajednički brojač, vrednost promene i broj ponavljanja.
    public CounterAdder(Cell cell, int delta, int maxTicks)
    {
        // Vrednosti prosleđene konstruktoru dodeljujemo
        this.cell = cell;
        this.delta = delta;
        this.maxTicks = maxTicks;
    }

    // @Override označava da implementiramo metodu
    // definisanu u interfejsu Runnable.
    @Override
    public void run()
    {
        // Petlja se izvršava maxTicks puta.
        // Svakim prolaskom menjamo zajednički brojač
        // za vrednost delta.
        for (int i = 0; i < maxTicks; i++)
        {
            cell.inc(delta);
        }
    }

    // throws InterruptedException omogućava da se eventualni
    // prekid čekanja u join() prosledi pozivaocu metode.
    public static void main(String[] args) throws InterruptedException
    {

        // Broj operacija koje će svaka nit izvršiti.
        // final znači da promenljivoj ne možemo ponovo dodeliti vrednost.
        final int MAX_TICKS = 100000;

        // Pravimo jedan zajednički objekat klase Cell.
        // Njegova početna vrednost je 0.
        Cell cell = new Cell();

        // Pravimo prvu nit koja povećava brojač za 1.
        // Prosleđujemo joj zajednički Cell objekat.
        Thread up = new Thread(new CounterAdder(cell, 1, MAX_TICKS));

        // Pravimo drugu nit koja smanjuje brojač za 1.
        // Koristi isti Cell objekat kao i prva nit.
        Thread down = new Thread(new CounterAdder(cell, -1, MAX_TICKS));

        // Pokrećemo obe niti.
        // Pozivanje start() pokreće izvršavanje run() metode
        // u novoj niti.
        up.start();
        down.start();

        // Glavna nit čeka da se obe radne niti završe.
        // Bez join() mogli bismo da ispišemo rezultat
        // pre završetka svih operacija.
        up.join();
        down.join();

        // Ispisujemo konačnu vrednost zajedničkog brojača.
        // Očekivani rezultat je 0 jer jedna nit dodaje
        // 100000 jedinica, a druga oduzima isto toliko.
        System.out.println("Konačna vrednost: " + cell.get());
    }

    // Statička unutrašnja klasa koja predstavlja brojač.
    // static znači da za njeno kreiranje nije potreban
    // objekat spoljašnje klase CounterAdder.
    static class Cell
    {

        // LongAdder čuva zbir i omogućava da više niti
        // bezbedno dodaje vrednosti bez gubitka izmena.
        // Početna vrednost novog LongAdder objekta je 0.
        private LongAdder value = new LongAdder();

        // Metoda za promenu vrednosti brojača.
        // Pozitivna delta povećava, a negativna smanjuje zbir.
        public void inc(long delta)
        {
            // add() bezbedno dodaje prosleđenu vrednost.
            value.add(delta);
        }

        // Metoda koja vraća trenutni zbir brojača.
        public long get()
        {
            // sum() sabira vrednosti koje LongAdder interno čuva.
            // Nije atomski snimak ako druge niti istovremeno
            // menjaju brojač, ali ovde je pozivamo posle join().
            return value.sum();
        }
    }
}