package BankingSys;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BankService {

	private final String FILE_PATH = "bank_data.txt";
	
	private final String TXN_FILE = "transactions.txt";
	
	//Read file -> convert lines to Account objects
	public List<Account> readAllAccounts() {
		List<Account> accounts = new ArrayList<Account>();
		
		try(BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))){
			String line;
			while((line = br.readLine()) != null) {
				String data[] = line.split(",");
				
				String accNo = data[0];
				String name = data[1];
				
				//balance with clean-up
				data[2] = data[2].replaceAll("[^0-9.]", "");
				double bal = Double.parseDouble(data[2]);
				
				String pin = "0000" ;//default
						
						//if file has pin (4th field)
				if(data.length >= 4) {
					pin = data[3].trim();
				}
				
				Account acc = new Account(accNo, name, bal, pin);
				accounts.add(acc);
			}
		} catch (IOException e) {
			System.out.println("NO data file found, creating new..");
		}
		return accounts;
	}
	
	
	//write updated accounts back to file
	public void saveAllAccounts(List<Account> accounts) {
		try(BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
			for(Account a : accounts) {
				bw.write(a.toString());
				bw.newLine();
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	//transaction
	public void saveTransaction(Transaction txn) {
		try(BufferedWriter bw = new BufferedWriter(new FileWriter(TXN_FILE,true))){
			bw.write(txn.toString());
			bw.newLine();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	//create new account
	public void createAccount(String name, double initialBalance, String pin) {
		List<Account> accounts = readAllAccounts();
		String accNo = "10" +(accounts.size() +1);
		
		Account newAccount = new Account(accNo, name, initialBalance,pin);
		accounts.add(newAccount);
		
		saveAllAccounts(accounts);
		
		System.out.println("Account created successfully!");
		System.out.println("Your Account Number: " +accNo);
	}
	
	// Authenticate user
	public Account login(String accNo, String pin) {
		List<Account> accounts = readAllAccounts();
		
		for(Account a : accounts) {
			if(a.getAccountNumber().equals(accNo) && a.getPin().equals(pin)) {
				return a;
			}
		}
		return null;
	}
	
	//deposite
	public void deposit(Account acc, double amount) {
		List<Account> accounts = readAllAccounts();
		
		acc.setBalance(acc.getBalance()+amount);
		
		//save updated account
		for(Account a : accounts) {
			if(a.getAccountNumber().equals(acc.getAccountNumber())) {
				a.setBalance(acc.getBalance());
				break;
			}
		}
		
		saveAllAccounts(accounts);
		
		//add transaction log
		
		String time = java.time.LocalDate.now().toString();
		Transaction txn = new Transaction(acc.getAccountNumber(), "DEPOSIT", amount, time);
		saveTransaction(txn);
		System.out.println("Deposit successful!");
	}
	
	//withdraw
	public void withdraw(Account acc , double amount) {
		if(amount > acc.getBalance()) {
			System.out.println("Insufficient Balance!");
			return;
		}
		
		List<Account> accounts = readAllAccounts();
		
		acc.setBalance(acc.getBalance() - amount);
		
		for(Account a : accounts) {
			if(a.getAccountNumber().equals(acc.getAccountNumber())) {
				a.setBalance(acc.getBalance());
				break;
			}
		}
		
		saveAllAccounts(accounts);
		
		//add transaction log
		
		String time = java.time.LocalDate.now().toString();
		Transaction txn = new Transaction(acc.getAccountNumber(), "WITHDRAW", amount, time);
		saveTransaction(txn);
		System.out.println("Withdrawal Successfull!");
	}
		
		//show transaction
		
	public void showTransactions(String accNo) {
		 try (BufferedReader br = new BufferedReader(new FileReader(TXN_FILE))) {
		        String line;

		        System.out.println("\n----- TRANSACTION HISTORY -----");

		        while ((line = br.readLine()) != null) {
		            String data[] = line.split(",");
		            if (data[0].equals(accNo)) {
		                System.out.println("TYPE: " + data[1] +
		                                   " | AMOUNT: " + data[2] +
		                                   " | DATE: " + data[3]);
		            }
		        }
		    } catch (IOException e) {
		        System.out.println("No transactions yet!");
		    }
	}
		
		//transfering money
		 
	public void transferMoney(Account sender, String receiverAccNo, double amount) {
		
		List<Account> accounts = readAllAccounts();
		Account receiver = null;
		
		//find receiver account
		for(Account a : accounts) {
			if(a.getAccountNumber().equals(receiverAccNo)) {
				receiver = a;
				break;
			}
		}
		
		if(receiver == null) {
			System.out.println("Receiver account not found!");
			return;
		}
		
		//check balance
		if(amount > sender.getBalance()) {
			System.out.println("Insufficient Balance");
			return;
		}
		
		//deduct from sender
		sender.setBalance(sender.getBalance() - amount);
		
		//add to receiver
		receiver.setBalance(receiver.getBalance() + amount);
		
		//update both user in the list and save in file
		for(Account a : accounts) {
			if(a.getAccountNumber().equals(sender.getAccountNumber())) {
				a.setBalance(sender.getBalance());
			}
			if(a.getAccountNumber().equals(receiver.getAccountNumber())) {
				a.setBalance(receiver.getBalance());
			}
		}
		
		saveAllAccounts(accounts);
		
		//log transactions
		String time = java.time.LocalDate.now().toString();
		
		//sender log
		saveTransaction(new Transaction(sender.getAccountNumber(), "TRANSFER_OUT", amount, time));
		
	    //receiver log
		saveTransaction(new Transaction(receiverAccNo, "TRANSFER_IN", amount, time));	
	
		System.out.println("Transfer Successful!");
}
	public void deleteAccount(Account acc) {
		List<Account> accounts = readAllAccounts();
		
		//remove account from list
		accounts.removeIf(a -> a.getAccountNumber().equals(acc.getAccountNumber()));
		saveAllAccounts(accounts);
		
		//delete all transavtions of this account
		deleteTransactionsOfAccount(acc.getAccountNumber());
		
		System.out.println("Account Deleted Successfully!");
	}


	private void deleteTransactionsOfAccount(String accNo) {
		 List<String> newList = new ArrayList<>();

		    try (BufferedReader br = new BufferedReader(new FileReader(TXN_FILE))) {
		        String line;

		        while ((line = br.readLine()) != null) {
		            String data[] = line.split(",");
		            String txnAcc = data[0];

		            // Keep all transactions except the deleted account’s
		            if (!txnAcc.equals(accNo)) {
		                newList.add(line);
		            }
		        }
		    } catch (IOException e) {
		        System.out.println("No transactions found.");
		    }
		 // Write updated list back to file
		    try (BufferedWriter bw = new BufferedWriter(new FileWriter(TXN_FILE))) {
		        for (String l : newList) {
		            bw.write(l);
		            bw.newLine();
		        }
		    } catch (IOException e) {
		        throw new RuntimeException(e);
		    }
	}
}
