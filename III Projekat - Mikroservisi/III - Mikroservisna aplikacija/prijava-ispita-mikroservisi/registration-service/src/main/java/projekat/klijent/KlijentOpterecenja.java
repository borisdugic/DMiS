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

    private static final String URL =
            "http://localhost:8080/api/prijave";

    private static final int BROJ_ZAHTEVA = 50;
    private static final long ISPIT_ID = 1;
    private static final long POCETNI_STUDENT_ID = 7;

    private static final HttpClient HTTP_KLIJENT =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    // Pokrece konkurentno testiranje prijave ispita preko API Gateway-a.
    public static void main(String[] args) throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(BROJ_ZAHTEVA);

        CountDownLatch spremni = new CountDownLatch(BROJ_ZAHTEVA);
        CountDownLatch pocetak = new CountDownLatch(1);

        List<Future<Integer>> rezultati = new ArrayList<>();

        try {

            // Priprema 50 zahteva za razlicite studente.
            for (int i = 0; i < BROJ_ZAHTEVA; i++) {

                long studentId = POCETNI_STUDENT_ID + i;

                rezultati.add(executor.submit(() -> {

                    spremni.countDown();
                    pocetak.await();

                    return posaljiZahtev(studentId);
                }));
            }

            // Cekanje da sve niti budu spremne.
            spremni.await();

            System.out.println("========================================");
            System.out.println("[358] TEST KONKURENTNOSTI MIKROSERVISA");
            System.out.println("========================================");
            System.out.println("API Gateway: " + URL);
            System.out.println("Broj zahteva: " + BROJ_ZAHTEVA);
            System.out.println("ID ispita: " + ISPIT_ID);
            System.out.println("Studenti: 7 - 56");
            System.out.println("========================================");

            long pocetnoVreme = System.nanoTime();

            // Istovremeno pokretanje svih zahteva.
            pocetak.countDown();

            int uspesni = 0;
            int popunjenKapacitet = 0;
            int ostaliKonflikti = 0;
            int nedostupniServisi = 0;
            int ostaleGreske = 0;

            // Prikupljanje rezultata svih zahteva.
            for (Future<Integer> rezultat : rezultati) {

                int status = rezultat.get();

                switch (status) {
                    case 201 -> uspesni++;
                    case 409 -> popunjenKapacitet++;
                    case -2 -> ostaliKonflikti++;
                    case 503 -> nedostupniServisi++;
                    default -> ostaleGreske++;
                }
            }

            long trajanje = (System.nanoTime() - pocetnoVreme)
                    / 1_000_000;

            // Prikaz ukupnih rezultata testiranja.
            System.out.println();
            System.out.println("========================================");
            System.out.println("[358] REZULTATI TESTIRANJA");
            System.out.println("========================================");
            System.out.println("Ukupno zahteva: " + BROJ_ZAHTEVA);
            System.out.println("Uspesne prijave (201): " + uspesni);
            System.out.println("Popunjen kapacitet (409): "
                    + popunjenKapacitet);
            System.out.println("Ostali konflikti (409): "
                    + ostaliKonflikti);
            System.out.println("Nedostupni servisi (503): "
                    + nedostupniServisi);
            System.out.println("Ostale greske: " + ostaleGreske);
            System.out.println("Trajanje testa: " + trajanje + " ms");
            System.out.println("========================================");

        } finally {
            executor.shutdownNow();
        }
    }

    // Salje zahtev za prijavu jednog studenta preko API Gateway-a.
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

            // Preuzimanje identifikatora zahteva iz odgovora Gateway-a.
            String correlationId = odgovor.headers()
                    .firstValue("X-Correlation-Id")
                    .orElse("Nije dostupan");

            System.out.println(
                    "[358] Student ID: " + studentId
                            + " | HTTP status: " + odgovor.statusCode()
                            + " | Correlation ID: " + correlationId
                            + " | Odgovor: " + odgovor.body()
            );

            // Razlikovanje popunjenog kapaciteta od ostalih konflikata.
            if (odgovor.statusCode() == 409
                    && !odgovor.body().contains(
                    "Kapacitet ispita je popunjen.")) {
                return -2;
            }

            return odgovor.statusCode();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "[358] Student ID: " + studentId
                            + " | Zahtev je prekinut."
            );

            return -1;

        } catch (Exception e) {

            System.out.println(
                    "[358] Student ID: " + studentId
                            + " | Greska: " + e.getMessage()
            );

            return -1;
        }
    }
}