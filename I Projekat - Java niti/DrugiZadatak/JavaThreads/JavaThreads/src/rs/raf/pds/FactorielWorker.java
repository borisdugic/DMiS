package rs.raf.pds;

import java.util.concurrent.atomic.AtomicInteger;
// A2 - Tačka 2: Koristimo BigInteger za tačno računanje velikih faktorijela.
import java.math.BigInteger;

public class FactorielWorker implements Runnable{

	static class FactorielValue {
		// A2 - Tačka 2: BigInteger čuva tačan rezultat faktorijela.
		BigInteger value = BigInteger.ONE;
		
		AtomicInteger currentValue;
		
		FactorielValue(int factValue){
			currentValue = new AtomicInteger(factValue);
		}
		public int getNextNumber() {
			return currentValue.getAndDecrement();
		}
		// A2 - Tačka 2: Množenje velikih brojeva pomoću BigInteger.
		public synchronized void mul(BigInteger val) {
			value = value.multiply(val);
		}

		// A2 - Tačka 2: Vraćamo tačnu vrednost faktorijela kao BigInteger.
		public BigInteger get() {
			return value;
		}
	}
	
	public static final int FACTORIEL_NUMBER = 150;
	public static final int NUM_THREADS = 3;
	
	private FactorielValue fact;
	
	FactorielWorker(FactorielValue fact){
		this.fact = fact;
	}
	
	@Override
	public void run() {
		// A2 - Tačka 2: Svaka nit čuva svoj međuproizvod kao BigInteger.
		BigInteger tempValue = BigInteger.ONE;
		
		while(true) {
			int nextValue = fact.getNextNumber();	// ovo je atomska operacija, koristi se atomska promenljiva pa ne treba da se stiti sa lock-om!
			
			// Tekuća vrednost ce svaki put da se smanji za 1, pa moze da ode ispod 1
			// To je signal za worker nit da zavrsi rad
			if (nextValue <=1)	
				break;
			// A2 - Tačka 2: Množimo lokalni međuproizvod pomoću BigInteger.
			tempValue = tempValue.multiply(BigInteger.valueOf(nextValue));
			//factResult.mul(nextValue); moze i ovako, s tim sto je onda donja naredba suvisna
		}
		fact.mul(tempValue);
	}
	
	public static void main(String[] args) {
		// Proveravamo da li su prosleđena oba argumenta komandne linije.
		if (args.length != 2) {
			System.out.println("Uneto manje od 2 argumenta!");
			return;
		}

		// A2 - Tačka 3: Čitamo broj za faktorijel i broj niti iz argumenata komandne linije.
		int factorialNumber = Integer.parseInt(args[0]);
		int numThreads = Integer.parseInt(args[1]);

		// Faktorijel računamo za nenegativne brojeve, uz najmanje jednu nit.
		if (factorialNumber < 0 || numThreads < 1) {
			System.out.println("Broj mora biti nenegativan, a broj niti pozitivan.");
			return;
		}

		// Inicijalizujemo pocetnu vrednost za racunanje faktorijela
		//A2 - Tačka 3: dodajemo vrednost iz argumenta za broj faktorijela
		FactorielValue fv = new FactorielValue(factorialNumber);

		//A2 - Tačka 3: dodajemo vrednost iz argumenta za broj niti
		Thread[] threads = new Thread[numThreads];
		
		long t = System.nanoTime();

		//A2 - Tačka 3: dodajemo vrednost za niti koja nije konstanta
		for (int i=0; i< numThreads; i++) {
			FactorielWorker fw = new FactorielWorker(fv); // Referenca na zajednicki objekat FactorielValue se deli svim nitima
			threads[i] = new Thread(fw);
			threads[i].start();
		}
		
		// Čekanje da sve niti završe svoj rad
		//A2 - Tačka 3: dodajemo vrednost za niti koja nije konstanta
		for (int i=0; i<numThreads; i++)
			try {
				threads[i].join();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		// A2 - Tačka 1: Ispravljena greška u računanju vremena (jedna nula viška u deliocu).
		// A2 - Tačka 2: Koristimo %s za ispis tačnog BigInteger rezultata.
		// A2 - Tačka 3: dodajemo vrednost za broj fakotijel koja nije konstanta
		System.out.printf("Faktorijel od %d je %s\nIzracunat za vreme %f ms\n", factorialNumber, fv.get(), (double)(System.nanoTime()-t)/1000000.0);
	}

	

}
