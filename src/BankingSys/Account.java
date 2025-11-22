package BankingSys;

public class Account {

	private String accountNumber;
	private String name;
	private double balance;
	private String pin;
	
	
	public Account(String accountNumber, String name, double balance, String pin) {
		super();
		this.accountNumber = accountNumber;
		this.name = name;
		this.balance = balance;
		this.pin = pin;
	}


	public String getAccountNumber() {
		return accountNumber;
	}


	public String getName() {
		return name;
	}


	public double getBalance() {
		return balance;
	}
	
	public String getPin() {
		return pin;
	}


	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}


	public void setName(String name) {
		this.name = name;
	}


	public void setBalance(double balance) {
		this.balance = balance;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}

	@Override
	public String toString() {
		return   accountNumber + ", " + name + ", " + balance + "," +pin;
	}
	
	
}
