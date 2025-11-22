package BankingSys;

public class Transaction {

	private String accountNumber;
	private String type; //deposite /withdraw
	private double amount;
	private String timestamp;
	
	
	public Transaction(String accountNumber, String type, double amount, String timestamp) {
		super();
		this.accountNumber = accountNumber;
		this.type = type;
		this.amount = amount;
		this.timestamp = timestamp;
	}


	@Override
	public String toString() {
		return  accountNumber + ", " + type + ", " + amount + ", "
				+ timestamp ;
	}
	
	
}
