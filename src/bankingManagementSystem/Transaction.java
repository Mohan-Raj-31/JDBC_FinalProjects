package bankingManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Transaction {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Transaction(Connection con) {

		this.con = con;

	}

	public void transactionMenu() {

		while (true) {

			System.out.println("\n========== TRANSACTION MANAGEMENT ==========");
			System.out.println("1. Fund Transfer");
			System.out.println("2. Transaction History");
			System.out.println("3. Today's Transactions");
			System.out.println("4. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				fundTransfer();
				break;

			case 2:
				transactionHistory();
				break;

			case 3:
				todaysTransactions();
				break;

			case 4:
				return;

			default:
				System.out.println("Invalid Choice.");
			}

		}

	}

	// ---------------------------------------------------------------------------------------------
	public void fundTransfer() {

		System.out.print("Enter From Account Number : ");
		int fromAccount = sc.nextInt();

		System.out.print("Enter To Account Number : ");
		int toAccount = sc.nextInt();

		System.out.print("Enter Transfer Amount : ");
		double amount = sc.nextDouble();

		try {

			con.setAutoCommit(false);

			String checkSql = "SELECT balance FROM accounts WHERE account_no = ?";

			PreparedStatement ps = con.prepareStatement(checkSql);

			// Check From Account
			ps.setInt(1, fromAccount);
			ResultSet rs = ps.executeQuery();

			if (!rs.next()) {
				System.out.println("From Account Not Found.");
				con.rollback();
				return;
			}

			double fromBalance = rs.getDouble("balance");

			// Check To Account
			ps.setInt(1, toAccount);
			rs = ps.executeQuery();

			if (!rs.next()) {
				System.out.println("To Account Not Found.");
				con.rollback();
				return;
			}

			if (amount > fromBalance) {
				System.out.println("Insufficient Balance.");
				con.rollback();
				return;
			}

			// Deduct Balance
			String deductSql = "UPDATE accounts SET balance = balance - ? WHERE account_no = ?";

			PreparedStatement deductPs = con.prepareStatement(deductSql);

			deductPs.setDouble(1, amount);
			deductPs.setInt(2, fromAccount);

			deductPs.executeUpdate();

			// Add Balance
			String addSql = "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";

			PreparedStatement addPs = con.prepareStatement(addSql);

			addPs.setDouble(1, amount);
			addPs.setInt(2, toAccount);

			addPs.executeUpdate();

			// Debit Entry
			String transactionSql = """
					INSERT INTO transactions(account_no, transaction_type, amount)
					VALUES (?, ?, ?)
					""";

			PreparedStatement transactionPs = con.prepareStatement(transactionSql);

			transactionPs.setInt(1, fromAccount);
			transactionPs.setString(2, "Debit");
			transactionPs.setDouble(3, amount);
			transactionPs.executeUpdate();

			// Credit Entry
			transactionPs.setInt(1, toAccount);
			transactionPs.setString(2, "Credit");
			transactionPs.setDouble(3, amount);
			transactionPs.executeUpdate();

			con.commit();

			System.out.println("Fund Transfer Successful...");

			transactionPs.close();
			deductPs.close();
			addPs.close();
			ps.close();
			rs.close();

		} catch (SQLException e) {

			try {
				con.rollback();
			} catch (SQLException ex) {
				System.out.println(ex.getMessage());
			}

			System.out.println(e.getMessage());

		} finally {

			try {
				con.setAutoCommit(true);
			} catch (SQLException e) {
				System.out.println(e.getMessage());
			}

		}

	}

	// --------------------------------------------------------------------------------------
	public void transactionHistory() {

		System.out.print("Enter Account Number : ");
		int accountNo = sc.nextInt();

		String sql = """
				SELECT *
				FROM transactions
				WHERE account_no = ?
				ORDER BY transaction_date DESC
				""";

		try {
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, accountNo);

			ResultSet rs = ps.executeQuery();
			boolean found = false;

			System.out.println("\n==============================================================================================");
			System.out.printf("%-10s %-12s %-15s %-12s %-25s%n",
					"Trans ID", "Account No", "Type", "Amount", "Date & Time");
			System.out.println("----------------------------------------------------------------------------------------------");

			while (rs.next()) {
				found = true;
				printTransaction(rs);
			}

			if (!found) {
				System.out.println("No Transactions Found.");
			}
			
			System.out.println("==============================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------------------------------------------------------
	public void todaysTransactions() {

		String sql = """
				SELECT *
				FROM transactions
				WHERE DATE(transaction_date) = CURDATE()
				ORDER BY transaction_date DESC
				""";

		try {
			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();

			boolean found = false;

			System.out.println("\n==============================================================================================");
			System.out.printf("%-10s %-12s %-15s %-12s %-25s%n",
					"Trans ID", "Account No", "Type", "Amount", "Date & Time");
			System.out.println("----------------------------------------------------------------------------------------------");

			while (rs.next()) {

				found = true;
				printTransaction(rs);

			}

			if (!found) {
				System.out.println("No Transactions Found Today.");
			}
			
			System.out.println("==============================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}
	
	// ------------------------------------------------------------------------------------------------------------
	private void printTransaction(ResultSet rs) throws SQLException {

		System.out.printf("%-10d %-12d %-15s %-12.2f %-25s%n",
				rs.getInt("transaction_id"),
				rs.getInt("account_no"),
				rs.getString("transaction_type"),
				rs.getDouble("amount"),
				rs.getTimestamp("transaction_date"));
	}

}