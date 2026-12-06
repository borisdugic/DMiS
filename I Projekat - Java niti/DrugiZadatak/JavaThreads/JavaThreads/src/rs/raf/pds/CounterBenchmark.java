
package rs.raf.pds;

// Zadatak A1 - poređenje pet brojača sa različitim načinima sinhronizacije.
// Svaki brojač testiramo 10 puta i pratimo tačnost i brzinu izvršavanja.
public class CounterBenchmark {

    // Broj operacija po niti i broj ponavljanja svakog testa.
    private static final int MAX_TICKS = 1_000_000;
    private static final int BROJ_TESTOVA = 10;

    // Pokreće dve niti i meri ukupno vreme njihovog izvršavanja.
    // Runnable predstavlja zadatak koji će odgovarajuća nit izvršavati.
    private static double izmeriVreme(Runnable zadatak1, Runnable zadatak2)
            throws InterruptedException {

        // Kreiramo dve niti kojima prosleđujemo zadatke.
        Thread nit1 = new Thread(zadatak1);
        Thread nit2 = new Thread(zadatak2);

        // Beležimo početno vreme u nanosekundama.
        long pocetak = System.nanoTime();

        // Pokrećemo obe niti.
        nit1.start();
        nit2.start();

        // Čekamo da obe niti završe pre zaustavljanja merenja.
        nit1.join();
        nit2.join();

        // Beležimo završno vreme.
        long kraj = System.nanoTime();

        // Računamo proteklo vreme i pretvaramo ga u milisekunde.
        return (kraj - pocetak) / 1_000_000.0;
    }

    public static void main(String[] args) throws InterruptedException
    {
        // Nazivi brojača koje ćemo redom testirati.
        String[] nazivi = {
                "Counter",
                "CounterSync",
                "CounterLock",
                "CounterAtom",
                "CounterAdder"
        };

        System.out.println("=== POREĐENJE BROJAČA ===");
        System.out.println("Broj operacija po niti: " + MAX_TICKS);
        System.out.println("Broj testova: " + BROJ_TESTOVA);

        // Spoljašnja petlja prolazi kroz svih pet vrsta brojača.
        for (int tip = 0; tip < nazivi.length; tip++)
        {
            // Promenljive za prikupljanje statistike trenutnog brojača.
            int brojGresaka = 0;
            long najveceOdstupanje = 0;
            double ukupnoVreme = 0;

            // Svaki brojač testiramo 10 puta.
            for (int test = 0; test < BROJ_TESTOVA; test++)
            {
                // Zadaci za povećavanje i smanjivanje zajedničkog brojača.
                Runnable up;
                Runnable down;

                // Konačna vrednost brojača i vreme jednog testa.
                long rezultat;
                double vreme;

                // Biramo vrstu brojača.
                // U svakom testu pravimo novi Cell kako bismo počeli od nule.
                switch (tip)
                {
                    case 0:
                    {
                        // Običan brojač bez sinhronizacije.
                        Counter.Cell cell = new Counter.Cell();

                        up = new Counter(cell, 1, MAX_TICKS);
                        down = new Counter(cell, -1, MAX_TICKS);

                        vreme = izmeriVreme(up, down);
                        rezultat = cell.get();
                        break;
                    }

                    case 1:
                    {
                        // Brojač koji koristi synchronized za zaštitu vrednosti.
                        CounterSync.CellSync cell = new CounterSync.CellSync();

                        up = new CounterSync(cell, 1, MAX_TICKS);
                        down = new CounterSync(cell, -1, MAX_TICKS);

                        vreme = izmeriVreme(up, down);
                        rezultat = cell.get();
                        break;
                    }

                    case 2:
                    {
                        // Brojač koji koristi ReentrantLock za zaključavanje.
                        CounterLock.CellLock cell = new CounterLock.CellLock();

                        up = new CounterLock(cell, 1, MAX_TICKS);
                        down = new CounterLock(cell, -1, MAX_TICKS);

                        vreme = izmeriVreme(up, down);
                        rezultat = cell.get();
                        break;
                    }

                    case 3:
                    {
                        // Brojač koji koristi AtomicLong za atomske izmene.
                        CounterAtom.CellAtom cell = new CounterAtom.CellAtom();

                        up = new CounterAtom(cell, 1, MAX_TICKS);
                        down = new CounterAtom(cell, -1, MAX_TICKS);

                        vreme = izmeriVreme(up, down);
                        rezultat = cell.get();
                        break;
                    }

                    case 4:
                    {
                        // Nova varijanta brojača koja koristi LongAdder.
                        CounterAdder.Cell cell = new CounterAdder.Cell();

                        up = new CounterAdder(cell, 1, MAX_TICKS);
                        down = new CounterAdder(cell, -1, MAX_TICKS);

                        vreme = izmeriVreme(up, down);
                        rezultat = cell.get();
                        break;
                    }

                    // Prijavljujemo grešku ako tip brojača nije prepoznat.
                    default:
                        throw new IllegalStateException("Nepoznat tip brojača");
                }

                if (rezultat != 0)
                {
                    brojGresaka++;
                }

                // Računamo apsolutno odstupanje od očekivane nule.
                long odstupanje = Math.abs(rezultat);

                // Pamtimo najveće odstupanje među svim testovima.
                if (odstupanje > najveceOdstupanje)
                {
                    najveceOdstupanje = odstupanje;
                }

                // Sabiramo vreme trenutnog testa sa prethodnim vremenima.
                ukupnoVreme += vreme;
            }

            // Računamo prosečno vreme izvršavanja za 10 testova.
            double prosecnoVreme = ukupnoVreme / BROJ_TESTOVA;

            // Ispisujemo rezultate za trenutni brojač.
            System.out.println("\nBrojač: " + nazivi[tip]);
            System.out.println("Pogrešnih rezultata: " + brojGresaka);
            System.out.println("Najveće odstupanje: " + najveceOdstupanje);

            // %.3f prikazuje broj sa tri decimale
            System.out.printf("Prosečno vreme: %.3f ms%n",prosecnoVreme);
        }
    }
}