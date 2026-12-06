package rs.raf.pds.v2.z3;

import java.io.File;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
// C2 - Tačka 1: Provera da li je fajl .txt ili .java.
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

// C2 - Tačka 2:
import java.util.concurrent.atomic.AtomicLong;

public class Indexer implements Runnable {
	private final BlockingQueue<File> queue;

	// C2 - Tačka 2: Čuvanje broja pojavljivanja ključne reči za svaki fajl.
	private final ConcurrentHashMap<String, Integer> map;
	// C2 - Tačka 1: Ključna reč koju tražimo u fajlovima.
	private final String keyword;
	
	private volatile int indexCounter = 0;

	// C2 - Tačka 2: Ukupan broj pojavljivanja ključne reči u svim fajlovima.
	private final AtomicLong totalCount;

	// C2 - Tačka 2: Mapa čuva putanju fajla i broj pojavljivanja.
	public Indexer(BlockingQueue<File> queue, ConcurrentHashMap<String, Integer> map,String keyword,AtomicLong totalCount) {
		this.queue = queue;
		this.map = map;
		this.keyword = keyword;
		this.totalCount = totalCount;
	}

	@Override
	public void run() {
		try {
			while (true) {

				// C1 - Tačka 2: Uzimamo sledeći fajl iz reda.
				File file = queue.take();

				// Ako stigne poison pill, završavamo rad niti.
				if (file == FileCrawler.POISON_PILL) {
					break;
				}

				// Indeksiramo fajl i povećavamo brojač.
				indexFile(file);
				indexCounter++;
			}

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}

		System.out.printf(
				Thread.currentThread().getName() + " indeksirao %d fajlova\n",
				indexCounter
		);
	}


	void indexFile(File file) {

		// C2 - Tačka 1: Obrađujemo samo .txt i .java fajlove.
		String fileName = file.getName().toLowerCase();

		if (!fileName.endsWith(".txt") && !fileName.endsWith(".java")) {
			return;
		}

		try {
			// Čitamo sadržaj fajla.
			String content = Files.readString(
					file.toPath(),
					StandardCharsets.UTF_8
			);

			// C2 - Tačka 1: Brojanje pojavljivanja ključne reči.
			int count = 0;
			int position = 0;

			while ((position = content.indexOf(keyword, position)) != -1) {
				count++;
				position += keyword.length();
			}

			// C2 - Tačka 2: Čuvanje rezultata u zajedničkoj ConcurrentHashMap.
			map.put(file.getAbsolutePath(), count);

			// C2 - Tačka 2: Dodavanje broja pojavljivanja u ukupni AtomicLong brojač.
			totalCount.addAndGet(count);

			// C2 - Tačka 1: Ispis broja pojavljivanja u fajlu.
			System.out.println(file.getName() + ": " + count);

		} catch (IOException e) {
			System.out.println("Greška pri čitanju fajla: " + file.getName());
		}
	}
	public int getCounter() {
		return indexCounter;
	}
}
