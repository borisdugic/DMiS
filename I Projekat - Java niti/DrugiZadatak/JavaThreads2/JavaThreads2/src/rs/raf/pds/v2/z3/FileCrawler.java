
package rs.raf.pds.v2.z3;

import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public class FileCrawler implements Runnable {

	// C1 - Tačka 2: Poseban fajl koji označava kraj indeksiranja.
	public static final File POISON_PILL = new File("__POISON_PILL__");

	private final BlockingQueue<File> fileQueue;
	private final File root;

	FileCrawler(BlockingQueue<File> fileQueue, File root) {
		this.fileQueue = fileQueue;
		this.root = root;
	}

	public void run() {
		try {
			crawl(root);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private void crawl(File root) throws InterruptedException {

		// C1 - Tačka 1: Ako je prosleđen fajl, direktno ga dodajemo u red.
		if (root.isFile()) {
			fileQueue.put(root);
			return;
		}

		// Provera da li direktorijum postoji i da li može da se pročita.
		if (!root.exists() || !root.isDirectory()) {
			System.out.println("Neispravan direktorijum: " + root.getPath());
			return;
		}

		File[] entries = root.listFiles();

		if (entries == null) {
			System.out.println("Nije moguce procitati direktorijum: " + root.getPath());
			return;
		}

		for (File entry : entries) {
			if (entry.isDirectory()) {
				System.out.println("Indeksiranje direktorijuma: " + entry.getPath());
				crawl(entry);
			} else {
				// if (!alreadyIndexed(entry))
				fileQueue.put(entry);
			}
		}
	}

	// C2 - Tačka 1: Metoda prima direktorijum i ključnu reč.
	public static void startIndexing(File root, String keyword) {

		final int BOUND = 100;
		final int N_CONSUMERS = Runtime.getRuntime().availableProcessors();

		// Provera da li prosleđena putanja postoji.
		if (!root.exists()) {
			System.out.println("Greska: Putanja ne postoji: " + root.getPath());
			return;
		}

		// Provera da li je prosleđena putanja direktorijum.
		if (!root.isDirectory()) {
			System.out.println("Greska: Prosledjena putanja nije direktorijum.");
			return;
		}

		// Provera da li direktorijum može da se pročita.
		File[] rootFiles = root.listFiles();

		if (rootFiles == null) {
			System.out.println("Greska: Nije moguce procitati direktorijum: " + root.getPath());
			return;
		}

		List<Thread> producers = new LinkedList<Thread>();
		Thread[] consumers = new Thread[N_CONSUMERS];

		BlockingQueue<File> queue = new LinkedBlockingQueue<File>(BOUND);

		// C2 - Tačka 2: Zajednička mapa rezultata za sve potrošačke niti.
		ConcurrentHashMap<String, Integer> indexMap = new ConcurrentHashMap<String, Integer>();

		// C2 - Tačka 2: Zajednički brojač za sve potrošačke niti.
		AtomicLong totalCount = new AtomicLong(0);

		for (File f : rootFiles) {
			Thread t = new Thread(new FileCrawler(queue, f));
			producers.add(t);
			t.start();
		}

		System.out.printf("Startovano %d producer-a\n", producers.size());

		for (int i = 0; i < N_CONSUMERS; i++) {
			// C2 - Tačka 1: Svakom potrošaču prosleđujemo ključnu reč.
			// C2 - Tačka 2: Svim potrošačima prosleđujemo isti ukupni brojač.
			consumers[i] = new Thread(new Indexer(queue, indexMap, keyword, totalCount));
			consumers[i].setName("Consumer-" + (i + 1));
			consumers[i].start();
		}

		// Čekanje da završe!
		for (Thread producer : producers) {
			try {
				producer.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}

		// C1 - Tačka 2: Šaljemo po jedan poison pill svakoj potrošačkoj niti.
		for (int i = 0; i < N_CONSUMERS; i++) {
			try {
				queue.put(POISON_PILL);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}

		for (int i = 0; i < N_CONSUMERS; i++) {
			try {
				consumers[i].join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}

		System.out.printf("Zavrseno indeksiranje. Ukupno %d fajlova!\n", indexMap.size());

		// C2 - Tačka 3: Ispis ukupnog broja pojavljivanja ključne reči.
		System.out.println("Ukupan broj pojavljivanja reci '" + keyword + "': " + totalCount.get());

		// C2 - Tačka 3: Pronalaženje fajla sa najviše pojavljivanja ključne reči.
		String maxFile = null;
		int maxCount = -1;

		for (var entry : indexMap.entrySet()) {
			if (entry.getValue() > maxCount) {
				maxCount = entry.getValue();
				maxFile = entry.getKey();
			}
		}

		// C2 - Tačka 3: Ispis fajla sa najviše pojavljivanja.
		if (maxFile != null) {
			System.out.println("Fajl sa najvise pojavljivanja: " + maxFile);
			System.out.println("Broj pojavljivanja: " + maxCount);
		} else {
			System.out.println("Nema obradjenih .txt ili .java fajlova.");
		}
	}

	public static void main(String[] args) {

		// C2 - Tačka 1: Program prima direktorijum i ključnu reč.
		if (args.length != 2) {
			System.out.println("Startovanje: FileCrawler naziv_direktorijuma kljucna_rec");
			System.exit(0);
		}

		File root = new File(args[0]);
		String keyword = args[1];

		// C2 - Tačka 1: Prosleđujemo direktorijum i ključnu reč.
		startIndexing(root, keyword);
	}
}
