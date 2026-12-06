package rs.raf.pds.v2.z2;

// B2 - Tačka 1: Stanje računa čuvamo kao običan int.
//import java.util.concurrent.atomic.AtomicInteger;

// B2 - Tačka 1: Zaključavanje štiti stanje računa od istovremenog pristupa niti.
import java.util.concurrent.locks.ReentrantLock;

public class Account {
	
	private final int accountId;
	// B2 - Tačka 1: Stanje računa čuvamo kao običan int.
	private int balance;
	// B2 - Tačka 1: Zaključavanje štiti stanje računa od istovremenog pristupa niti.
	private final ReentrantLock lock = new ReentrantLock();
	
	public Account(int accountId, int balance) {
		this.accountId = accountId;
		// B2 - Tačka 1: Stanje računa čuvamo kao običan int.
		this.balance = balance;
		//this.balance = new AtomicInteger(balance);
	}
	public int getId() {
		return accountId;
	}
	// B2 - Tačka 1: Dodavanje novca dozvoljeno je samo uz zaključan račun.
	public void addAmount(int value) {
		if (!lock.isHeldByCurrentThread()) {
			throw new IllegalStateException("Racun mora biti zakljucan");
		}

		balance += value;
	}

	// B2 - Tačka 1: Oduzimanje novca dozvoljeno je samo uz zaključan račun.
	public void subAmount(int value) {
		if (!lock.isHeldByCurrentThread()) {
			throw new IllegalStateException("Racun mora biti zakljucan");
		}

		balance -= value;
	}

	// B2 - Tačka 1: Stanje računa sme da se čita samo dok je račun zaključan.
	public int getBalance() {
		if (!lock.isHeldByCurrentThread()) {
			throw new IllegalStateException("Racun mora biti zakljucan");
		}

		return balance;
	}
	// B2 - Tačka 1: Zaključavanje štiti stanje računa od istovremenog pristupa niti.
	// metoda za pristup zakljucanimom racunu
	public ReentrantLock getLock() {
		return lock;
	}
	
}
