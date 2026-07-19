package bankingManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Account {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Account(Connection con) {
		this.con = con;
	}

	public void accountMenu() {

		while (true) {

			System.out.println("\n========== ACCOUNT MANAGEMENT ==========");
			System.out.println("1. Create Account");
			System.out.println("2. Deposit Money");
			System.out.println("3. Withdraw Money");
			System.out.println("4. Check Balance");
			System.out.println("5. View All Accounts");
			System.out.println("6. Search Account");
			System.out.println("7. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				createAccount();
				break;

			case 2:
				depositMoney();
				break;

			case 3:
				withdrawMoney();
				break;

			case 4:
				checkBalance();
				break;

			case 5:
				viewAllAccounts();
				break;

			case 6:
				searchAccount();
				break;

			case 7:
				return;

			default:
				System.out.println("Invalid Choice.");
			}

		}

	}

	// --------------------------------------------------------------------
	public void createAccount() {

		System.out.print("Enter Customer ID : ");
		int customerId = sc.nextInt();
		sc.nextLine();

		String checkSql = "SELECT * FROM customers WHERE customer_id = ?";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkSql);
			checkPs.setInt(1, customerId);

			ResultSet rs = checkPs.executeQuery();

			if (!rs.next()) {
				System.out.println("Customer Not Found.");
				rs.close();
				checkPs.close();
				return;
			}

			rs.close();
			checkPs.close();

			System.out.println("Select Account Type");
			System.out.println("1. Saving");
			System.out.println("2. Current");
			System.out.print("Enter Your Choice : ");
			int choice = sc.nextInt();
			sc.nextLine();

			String accountType;
			switch (choice) {
			case 1:
				accountType = "Saving";
				break;
			case 2:
				accountType = "Current";
				break;
			default:
				System.out.println("Invalid Choice.");
				return;
			}

			System.out.print("Enter Initial Balance : ");
			double balance = sc.nextDouble();

			String sql = """
					INSERT INTO accounts
					(customer_id, account_type, balance)
					VALUES (?, ?, ?)
					""";

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, customerId);
			ps.setString(2, accountType);
			ps.setDouble(3, balance);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Account Created Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// ---------------------------------------------------------------------------------------------------------
	public void depositMoney() {

		System.out.print("Enter Account Number : ");
		int accountNo = sc.nextInt();

		String checkSql = "SELECT balance FROM accounts WHERE account_no = ?";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkSql);
			checkPs.setInt(1, accountNo);

			ResultSet rs = checkPs.executeQuery();

			if (!rs.next()) {
				System.out.println("Account Not Found.");

				rs.close();
				checkPs.close();

				return;
			}

			double balance = rs.getDouble("balance");

			rs.close();
			checkPs.close();

			System.out.print("Enter Deposit Amount : ");
			double amount = sc.nextDouble();

			if (amount <= 0) {

				System.out.println("Invalid Amount.");
				return;

			}

			String updateSql = "UPDATE accounts SET balance = ? WHERE account_no = ?";

			PreparedStatement ps = con.prepareStatement(updateSql);

			ps.setDouble(1, balance + amount);
			ps.setInt(2, accountNo);

			int rows = ps.executeUpdate();

			if (rows > 0) {

				String transactionSql = """
						INSERT INTO transactions(account_no, transaction_type, amount)
						VALUES (?, ?, ?)
						""";

				PreparedStatement transactionPs = con.prepareStatement(transactionSql);

				transactionPs.setInt(1, accountNo);
				transactionPs.setString(2, "Deposit");
				transactionPs.setDouble(3, amount);

				transactionPs.executeUpdate();

				transactionPs.close();

				System.out.println("Amount Deposited Successfully...");
				System.out.println("Current Balance : " + (balance + amount));

			}
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------------------------------------
	public void withdrawMoney() {

		System.out.print("Enter Account Number : ");
		int accountNo = sc.nextInt();

		String checkSql = "SELECT balance FROM accounts WHERE account_no = ?";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkSql);

			checkPs.setInt(1, accountNo);

			ResultSet rs = checkPs.executeQuery();

			if (!rs.next()) {

				System.out.println("Account Not Found.");

				rs.close();
				checkPs.close();

				return;

			}

			double balance = rs.getDouble("balance");

			rs.close();
			checkPs.close();

			System.out.print("Enter Withdraw Amount : ");
			double amount = sc.nextDouble();

			if (amount <= 0) {

				System.out.println("Invalid Amount.");
				return;

			}

			if (amount > balance) {

				System.out.println("Insufficient Balance.");
				return;

			}

			String updateSql = "UPDATE accounts SET balance = ? WHERE account_no = ?";

			PreparedStatement ps = con.prepareStatement(updateSql);

			ps.setDouble(1, balance - amount);
			ps.setInt(2, accountNo);

			int rows = ps.executeUpdate();

			if (rows > 0) {

				String transactionSql = """
						INSERT INTO transactions(account_no, transaction_type, amount)
						VALUES (?, ?, ?)
						""";

				PreparedStatement transactionPs = con.prepareStatement(transactionSql);

				transactionPs.setInt(1, accountNo);
				transactionPs.setString(2, "Withdraw");
				transactionPs.setDouble(3, amount);

				transactionPs.executeUpdate();

				transactionPs.close();

				System.out.println("Amount Withdrawn Successfully...");
				System.out.println("Current Balance : " + (balance - amount));

			}

			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// ------------------------------------------------------------------
	public void checkBalance() {

		System.out.print("Enter Account Number : ");
		int accountNo = sc.nextInt();

		String sql = "SELECT balance FROM accounts WHERE account_no = ?";

		try {

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, accountNo);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {

				System.out.println("Current Balance : " + rs.getDouble("balance"));

			} else {

				System.out.println("Account Not Found.");

			}

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// -----------------------------------------------------------------------------------------------
	public void viewAllAccounts() {

		String sql = """
				SELECT a.account_no,
				       c.customer_name,
				       a.account_type,
				       a.balance
				FROM accounts a
				JOIN customers c
				ON a.customer_id = c.customer_id
				""";

		try {

			PreparedStatement ps = con.prepareStatement(sql);

			ResultSet rs = ps.executeQuery();

			boolean found = false;
			
			System.out.println("\n=========================================================================");
			System.out.printf("%-12s %-20s %-15s %-15s%n",
					"Account No", "Customer Name", "Account Type", "Balance");
			System.out.println("-------------------------------------------------------------------------");

			while (rs.next()) {
				found = true;

				System.out.printf("%-12d %-20s %-15s %-15.2f%n",
						rs.getInt("account_no"),
						rs.getString("customer_name"),
						rs.getString("account_type"),
						rs.getDouble("balance"));
			}

			if (!found) {
				System.out.println("No Accounts Found.");
			}
			
			System.out.println("=========================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ----------------------------------------------------------------------------------------------------
	public void searchAccount() {

		System.out.print("Enter Account Number : ");
		int accountNo = sc.nextInt();

		String sql = """
				SELECT a.account_no,
					   c.customer_name,
					   a.account_type,
					   a.balance
				FROM accounts a
				JOIN customers c
				ON a.customer_id = c.customer_id
				WHERE a.account_no = ?
				""";

		try {

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, accountNo);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {

				System.out.println("\n========== ACCOUNT DETAILS ==========");
				System.out.println("Account Number : " + rs.getInt("account_no"));
				System.out.println("Customer Name  : " + rs.getString("customer_name"));
				System.out.println("Account Type   : " + rs.getString("account_type"));
				System.out.println("Balance        : " + rs.getDouble("balance"));

			} else {

				System.out.println("Account Not Found.");

			}

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

}
