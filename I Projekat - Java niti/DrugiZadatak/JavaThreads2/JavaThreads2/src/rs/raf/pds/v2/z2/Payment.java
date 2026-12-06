package rs.raf.pds.v2.z2;

public class Payment {
	// B3 - Tačka 1: Posebna transakcija koja označava kraj rada.
	public static final Payment POISON_PILL = new Payment(-1, -1, 0);
	//POISON_PILL je posebna transakcija koju nećemo obrađivati kao običan prenos novca.
	// ID-jevi -1 služe da je razlikujemo od stvarnih transakcija, čiji su ID-jevi pozitivni.
	// Kada radnička nit preuzme ovu transakciju, znaće da treba da završi rad.

	final int accountId1;
	final int accountId2;
	final int amount;
	
	public Payment(int accountId1, int accountId2, int amount) {
		this.accountId1 = accountId1;
		this.accountId2 = accountId2;
		this.amount = amount;
	}
	
	public static Payment newPayment(int maxAccountId, int maxAmount) {
		int acc1 = (int) (((double)maxAccountId)*Math.random())+1;
		int acc2 = (int) (((double)maxAccountId)*Math.random())+1;
		if (acc2 == acc1)
			if ((acc2-1)!=0)
				acc2--;
			else 
				acc2++;
		// B1 - Tačka 2: Ispravljena greška, iznos se računa pomoću maxAmount.
		int amount = (int) (((double)maxAmount)*(Math.random()-0.5)*2.0);
		Payment p = new Payment(acc1, acc2, amount);
		
		return p;
		
	}
}
