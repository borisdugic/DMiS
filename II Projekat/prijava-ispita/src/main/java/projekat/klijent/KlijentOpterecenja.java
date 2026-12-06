package projekat.klijent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class KlijentOpterecenja {

    private static final String URL = "http://localhost:8080/api/prijave";

    private static final int BROJ_ZAHTEVA = 50;
    private static final long ISPIT_ID = 1;
    private static final long POCETNI_STUDENT_ID = 7;

    private static final HttpClient HTTP_KLIJENT = HttpClient.newHttpClient();

    // Pokrece konkurentno testiranje prijave ispita.
    public static void main(String[] args) throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(BROJ_ZAHTEVA);

        CountDownLatch spremni = new CountDownLatch(BROJ_ZAHTEVA);

        CountDownLatch pocetak = new CountDownLatch(1);

        List<Future<Integer>> rezultati = new ArrayList<>();

        try {

            // 1. Priprema svih zahteva za prijavu ispita.
            for (int i = 0; i < BROJ_ZAHTEVA; i++) {

                long studentId = POCETNI_STUDENT_ID + i;

                rezultati.add(executor.submit(() -> {

                    spremni.countDown();
                    pocetak.await();

                    return posaljiZahtev(studentId);
                }));
            }

            // 2. Cekanje da sve niti budu spremne.
            spremni.await();

            System.out.println("Pocetak testa konkurentnosti.");
            System.out.println("Broj zahteva: " + BROJ_ZAHTEVA);
            System.out.println("ID ispita: " + ISPIT_ID);
            System.out.println("--------------------------------");

            long pocetnoVreme = System.nanoTime();

            // 3. Istovremeno pokretanje svih zahteva.
            pocetak.countDown();

            int uspesni = 0;
            int konflikti = 0;
            int ostaleGreske = 0;

            // 4. Prikupljanje rezultata svih zahteva.
            for (Future<Integer> rezultat : rezultati) {

                int status = rezultat.get();

                if (status == 201) {
                    uspesni++;
                } else if (status == 409) {
                    konflikti++;
                } else {
                    ostaleGreske++;
                }
            }

            long trajanje = (System.nanoTime() - pocetnoVreme)
                    / 1_000_000;

            // 5. Prikaz ukupnih rezultata testiranja.
            System.out.println("--------------------------------");
            System.out.println("REZULTATI TESTIRANJA");
            System.out.println("Ukupno zahteva: " + BROJ_ZAHTEVA);
            System.out.println("Uspesne prijave (201): " + uspesni);
            System.out.println("Konflikti (409): " + konflikti);
            System.out.println("Ostale greske: " + ostaleGreske);
            System.out.println("Trajanje testa: " + trajanje + " ms");

        } finally {

            executor.shutdownNow();
        }
    }

    // Salje HTTP zahtev za prijavu jednog studenta na ispit.
    private static int posaljiZahtev(long studentId) {

        String json = """
                {
                    "studentId": %d,
                    "ispitId": %d
                }
                """.formatted(studentId, ISPIT_ID);

        HttpRequest zahtev = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {

            HttpResponse<String> odgovor = HTTP_KLIJENT.send(
                    zahtev,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println(
                    "Student ID: " + studentId
                            + " | HTTP status: " + odgovor.statusCode()
                            + " | Odgovor: " + odgovor.body()
            );

            return odgovor.statusCode();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "Student ID: " + studentId
                            + " | Zahtev je prekinut."
            );

            return -1;

        } catch (Exception e) {

            System.out.println(
                    "Student ID: " + studentId + " | Greska: " + e.getMessage()
            );
            return -1;
        }
    }
}