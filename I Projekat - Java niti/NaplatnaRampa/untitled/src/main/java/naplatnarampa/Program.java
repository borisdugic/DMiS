
package naplatnarampa;

public class Program {

    static void main() {

        // Kreira niz cena putarina za 4 kategorije vozila.
        int[] cene = {100, 200, 300, 400};

        // Kreira cenovnik na osnovu zadatog niza cena.
        Cenovnik cenovnik = new Cenovnik(cene);

        // Kreira pocetnu naplatnu stanicu koja ce se kopirati za rampu.
        NaplatnaStanica ns = new NaplatnaStanica();

        // Kreira rampu pod nazivom Kragujevac sa 3 stanice i srednjim vremenom dolaska od 1000 ms.
        AktivnaNaplatnaRampa rampa = new AktivnaNaplatnaRampa("Kragujevac", 3, 1000, ns);

        // Otvara rampu i prosledjuje joj cenovnik.
        rampa.otvori(cenovnik);

        // Glavni program ceka 5 sekundi dok rampa radi.
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Ispisuje trenutno stanje rampe.
        System.out.println("Stanje rampe: " + rampa);

        // Zatvara rampu, odnosno zaustavlja dolazak novih vozila.
        rampa.zatvori();

        // Ceka jos 2 sekunde.
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Ispisuje stanje rampe nakon zatvaranja.
        System.out.println("Stanje rampe nakon zatvaranja: " + rampa);

//        // Ponovo otvara rampu sa istim cenovnikom.
//        rampa.otvori(cenovnik);
//
//        // Pusta rampu da radi jos 2 sekunde.
//        try {
//            Thread.sleep(2000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        // Ispisuje stanje rampe nakon ponovnog otvaranja.
//        System.out.println("Stanje nakon ponovnog otvaranja: " + rampa);
//
//        // Ponovo zatvara rampu.
//        rampa.zatvori();

        // Prekida rad niti i zavrsava rad rampe.
        rampa.unisti();
    }
}
