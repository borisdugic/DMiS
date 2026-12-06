package rs.raf.pds.v2.z2;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;

import java.util.concurrent.atomic.AtomicInteger;

public class TransactionProcessingWorker implements Runnable{

	public static volatile boolean running = true;

	// B2 - Tačka 2: Brojač odbijenih transakcija.
	private static final AtomicInteger rejectedPayments = new AtomicInteger(0);
	// B4 - Tačka 1: Brojač uspešno obrađenih transakcija.
	private static final AtomicInteger processedPayments = new AtomicInteger(0);

	private final BlockingQueue<Payment> transactionsQueue;
	ConcurrentHashMap<Integer, Account> bankAccounts;
	
	public TransactionProcessingWorker(BlockingQueue<Payment> transactionsQueue, ConcurrentHashMap<Integer, Account> bankAccounts) {
		this.transactionsQueue = transactionsQueue;
		this.bankAccounts = bankAccounts;
	}
	
	@Override
	public void run() {
		while (true) {//B3 - Tačka 3
			// B1 - Tačka 1: Nit čeka novu transakciju ako je red prazan.
			//take()	Čeka dok se ne pojavi nova transakcija, kada se pojavi nastavi sa radom
			try {
				Payment p = transactionsQueue.take();

				// B3 - Tačka 2: Ako stigne poison pill, nit završava rad.
				if (p == Payment.POISON_PILL) {
					break;
				}

				// Obrađujemo običnu transakciju.
				process(p);

			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}
	}
	// II nacin
// B1 - Tačka 1: Čekamo do 100 ms na transakciju
//				// umesto neprekidnog proveravanja praznog reda.
//	@Override
//	public void run() {
//		while (running) {
//			try {
//
//				Payment p = transactionsQueue.poll(100, TimeUnit.MILLISECONDS);
//
//				if (p != null)
//					process(p);
//
//			} catch (InterruptedException e) {
//				Thread.currentThread().interrupt();
//				break;
//			}
//		}
//	}

	// B2 - Tačka 1: Zaključavanje štiti stanje računa od istovremenog pristupa niti.

	private void process(Payment p) {

		// Pronalazimo račune koji učestvuju u transakciji.
		Account acc1 = bankAccounts.get(p.accountId1);
		Account acc2 = bankAccounts.get(p.accountId2);

		Account first;
		Account second;

		// B2 - Tačka 1: Određujemo redosled zaključavanja računa.
		// Prvo zaključavamo račun sa manjim ID-jem da izbegnemo deadlock.
		// B2 - Tačka 3: Određujemo redosled zaključavanja računa.

		// Prvo biramo račun sa manjim ID-jem.
		if (acc1.getId() < acc2.getId()) {
			first = acc1;
			second = acc2;
		} else {
			first = acc2;
			second = acc1;
		}

		// Zaključavamo prvi račun.
		first.getLock().lock();

		try {
			// Zaključavamo drugi račun dok je prvi već zaključan.
			second.getLock().lock();

			try {
				// Oba računa su zaključana, pa bezbedno menjamo njihova stanja.

				// B2 - Tačka 2: Proveravamo da li pošiljalac ima dovoljno novca.
				if (p.amount > 0 && acc2.getBalance() >= p.amount) {
					acc1.addAmount(p.amount);
					acc2.subAmount(p.amount);

					// B4 - Tačka 1: Evidentiramo uspešnu transakciju.
					processedPayments.incrementAndGet();

				} else if (p.amount < 0 && acc1.getBalance() >= -p.amount) {
					acc1.addAmount(p.amount);
					acc2.subAmount(p.amount);

					// B4 - Tačka 1: Evidentiramo uspešnu transakciju.
					processedPayments.incrementAndGet();

				} else if (p.amount == 0) {
					// Transakcija sa iznosom nula ne menja stanje računa.
					// B4 - Tačka 4: Evidentiramo transakciju sa iznosom nula.
					processedPayments.incrementAndGet();

				} else {
					// Evidentiramo transakciju odbijenu zbog nedovoljno novca.
					rejectedPayments.incrementAndGet();
				}


			} finally {
				// Oslobađamo zaključavanje drugog računa.
				second.getLock().unlock();
			}

		} finally {
			// Oslobađamo zaključavanje prvog računa.
			first.getLock().unlock();
		}
	}

	public static void main(String[] args) {
		final int BOUND = 50;
		final int N_WORKERS = Runtime.getRuntime().availableProcessors();
		final int MAX_ACCOUNT_ID = 50;
		final int MAX_AMOUNT = 1000;
		final int MAX_PAYMENTS = 100;

		// B1 - Tačka 3: Dodajemo 1 kako bismo uvek pokrenuli najmanje jednog klijenta.
		final int NUM_PAYMENT_CLIENTS = 1 + (int) (((double)BOUND)*Math.random());
		BlockingQueue<Payment> transactionsQueue = new LinkedBlockingQueue<Payment>(BOUND);
		CountDownLatch synchronizer = new CountDownLatch(NUM_PAYMENT_CLIENTS);
		
		ConcurrentHashMap<Integer, Account> bankAccounts = initAccounts(MAX_ACCOUNT_ID);
		
		for (int i=0; i<NUM_PAYMENT_CLIENTS; i++) {
			Thread t = new Thread(
					new PaymentClient(transactionsQueue, synchronizer, MAX_ACCOUNT_ID, MAX_AMOUNT, MAX_PAYMENTS));
			t.setName("Payment-Client-"+i);
			t.start();
		}
		
		Thread[] tWorkers = new Thread[N_WORKERS];
		for (int i=0; i<N_WORKERS; i++) {
			TransactionProcessingWorker tpw = new TransactionProcessingWorker(transactionsQueue, bankAccounts);
			tWorkers[i]= new Thread(tpw);
			tWorkers[i].start();
		}
		
		try {
			synchronizer.await();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// B3 - Tačka 3:
		//running = false;
		// B3 - Tačka 3: Šaljemo po jedan poison pill svakoj radničkoj niti.
		for (int i = 0; i < N_WORKERS; i++) {
			try {
				transactionsQueue.put(Payment.POISON_PILL);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
		// B3 - Tačka 3: Čekamo da sve radničke niti završe obradu.
		try {
			for (int i = 0; i < N_WORKERS; i++) {
				tWorkers[i].join();
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return;
		}

		System.out.println("Ukupno Payment Client-a:"+NUM_PAYMENT_CLIENTS);	
		System.out.println("Ukupno stanje po racunima:");
		// B1 - Tačka 4: Uklonjeno nepotrebno čekanje od 5 sekundi.
		//stavljam u komentar ovo sto ne treba, necu brisati da znam da je bilo tu
//		try {
//			Thread.sleep(5000);
//		} catch (InterruptedException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}

		int totalBalance = 0;

		for (int i=1; i<=MAX_ACCOUNT_ID; i++) {
			Account acc = bankAccounts.get(i);

			// B2 - Tačka 1: Zaključavamo račun pre čitanja njegovog stanja.
			acc.getLock().lock();

			try {
				int balance = acc.getBalance();

				System.out.printf("Account %d, stanje=%d\n", acc.getId(), balance);
				totalBalance += balance;

			} finally {
				// Oslobađamo zaključavanje nakon čitanja.
				acc.getLock().unlock();
			}
		}
		// B4 - Tačka 3: Proveravamo da li je ukupan iznos novca ostao isti.
		System.out.println("Ukupan zbirni iznos je: " + totalBalance);

		if (totalBalance == 500_000) {
			System.out.println("Provera uspesna - ukupan iznos je 500000.");
		} else {
			System.out.println("Greska - ukupan iznos nije 500000!");
		}

		// B2 - Tačka 2: Ispisujemo ukupan broj odbijenih transakcija.
		System.out.println("Broj odbijenih transakcija: " + rejectedPayments.get());
		// B4 - Tačka 2: Ispisujemo broj uspešno obrađenih transakcija.
		System.out.println("Broj uspešnih transakcija: " + processedPayments.get());
	}
	public static ConcurrentHashMap<Integer, Account> initAccounts(int maxAccountId) {
		ConcurrentHashMap<Integer, Account> accounts = new ConcurrentHashMap<Integer, Account>();
		for (int i=1; i<=maxAccountId; i++) {
			// B2 - Tačka 1: Svaki račun počinje sa stanjem od 10.000.
			Account acc = new Account(i, 10_000);
			accounts.put(i, acc);
		}
		
		return accounts;
    }

}
