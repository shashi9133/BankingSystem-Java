package BankingSys;

import java.util.Scanner;

public class MainMenu {

	public static void main(String[] args) {
		
		BankService service = new BankService();
		Scanner sc = new Scanner(System.in);
		
		while(true) {
			System.out.println("\n==== Banking System ====");
			System.out.println("1. Create Account");
			System.out.println("2. Login");
			System.out.println("3. Exit");
			System.out.println("Enter choice: ");
			int ch = sc.nextInt();
			
			if(ch == 1) {
				System.out.println("Enter name: ");
				String name = sc.next();
				System.out.println("Enter initial amount: ");
				double bal = sc.nextDouble();
				System.out.println("Set 4-digit PIN:");
				String pin = sc.next();
				
				//small check
				if(pin.length() !=4) {
					System.out.println("PIN must be 4 digits. Try again.");
				} else {
					service.createAccount(name, bal, pin);
				}
				
				
			}
			
			else if(ch == 2) {
				System.out.println("Enter Account Number: ");
				String accNo = sc.next();
				
				System.out.println("Enter PIN: ");
				String pin = sc.next();
				
				Account acc = service.login(accNo,pin);
				
				if(acc == null) {
					System.out.println("Account not found!");
				} else {
					System.out.println("welcome " + acc.getName() + "!");
					userMenu(acc,service);
				}
			}
			else {
				System.out.println("Goodbye");
				break;
			}
		}

	}

	public  static void userMenu(Account acc, BankService service) {
		Scanner sc = new Scanner(System.in);
		
		while(true) {
			 System.out.println("\n----- ACCOUNT MENU -----");
	            System.out.println("1. Deposit");
	            System.out.println("2. Withdraw");
	            System.out.println("3. Check Balance");
	            System.out.println("4. Logout");
	            System.out.println("5. View Transaction History");
	            System.out.println("6. Transfer Money");
	            System.out.println("7. Delete Account");
	            System.out.print("Enter choice: ");
	            int ch = sc.nextInt();
	            
	            switch(ch) {
	            case 1:
	            	System.out.println("Enter amount: ");
	            	double d = sc.nextDouble();
	            	service.deposit(acc, d);
	            	break;
	            	
	            case 2:
	            	System.out.println("Enter amount: ");
	            	double w = sc.nextDouble();
	            	service.withdraw(acc, w);
	            	break;
	            	
	            case 3:
	            	System.out.println("Current Balance: " + acc.getBalance());
	            	break;
	            	
	            case 4:
	            	return;
	            	
	            case 5:
	            	service.showTransactions(acc.getAccountNumber());
	                break;
	                
	            case 6:
	            	System.out.println("Enter receiver account number:");
	            	String receiver = sc.next();
	            	
	            	System.out.println("Enter amount to transfer: ");
	            	double amt = sc.nextDouble();
	            	
	            	service.transferMoney(acc, receiver, amt);
	            	break;
	            	
	            case 7:
	            	System.out.println("Enter your PIN to confirm deletion: ");
	            	String confirmPin = sc.next();
	            	
	            	if(!confirmPin.equals(acc.getPin())) {
	            		System.out.println("Wrong PIN! Account not deleted.");
	            	} else {
	            		service.deleteAccount(acc);
	            		System.out.println("Logging you out...");
	            		return;
	            	}
	            	break;
	            }
		}
		
	}

}
