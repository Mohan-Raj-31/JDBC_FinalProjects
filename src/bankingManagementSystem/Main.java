package bankingManagementSystem;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

	static Scanner sc = new Scanner(System.in);

	private static Customer customer;
	private static Account account;
	private static Transaction transaction;

	public static void main(String[] args) {

		Connection con = DatabaseConnection.getConnection();

		if (con == null) {
			System.out.println("Failed to connect to the database.");
			return;
		}

		createTables(con);

		customer = new Customer(con);
		account = new Account(con);
		transaction = new Transaction(con);

		mainMenu(con);

	}

	// ----------------
	public static void createTables(Connection con) {

		try {

			String customerTable = """
					CREATE TABLE IF NOT EXISTS customers(
					    customer_id INT AUTO_INCREMENT PRIMARY KEY,
					    customer_name VARCHAR(100) NOT NULL,
					    mobile VARCHAR(10) NOT NULL UNIQUE,
					    email VARCHAR(100) NOT NULL UNIQUE,
					    address VARCHAR(200) NOT NULL
					)
					""";

			String accountTable = """
					CREATE TABLE IF NOT EXISTS accounts(
					    account_no INT AUTO_INCREMENT PRIMARY KEY,
					    customer_id INT NOT NULL,
					    account_type VARCHAR(20) NOT NULL,
					    balance DECIMAL(10,2) NOT NULL CHECK(balance >= 0),
					    FOREIGN KEY(customer_id)
					    REFERENCES customers(customer_id)
					    ON DELETE CASCADE
					)
					""";

			String transactionTable = """
					CREATE TABLE IF NOT EXISTS transactions(
					    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
					    account_no INT NOT NULL,
					    transaction_type VARCHAR(30) NOT NULL,
					    amount DECIMAL(10,2) NOT NULL,
					    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
					    FOREIGN KEY(account_no)
					    REFERENCES accounts(account_no)
					    ON DELETE CASCADE
					)
					""";

			Statement st = con.createStatement();

			st.executeUpdate(customerTable);
			st.executeUpdate(accountTable);
			st.executeUpdate(transactionTable);

			st.close();

			System.out.println("All Tables Created Successfully...");

		} catch (SQLException e) {

			System.out.println("Error Creating Tables : " + e.getMessage());

		}

	}

	// -----
	public static void mainMenu(Connection con) {

		while (true) {

			System.out.println("\n========== BANKING MANAGEMENT SYSTEM ==========");
			System.out.println("1. Customer Management");
			System.out.println("2. Account Management");
			System.out.println("3. Transaction Management");
			System.out.println("4. Exit");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				customer.customerMenu();
				break;
			case 2:
				account.accountMenu();
				break;
			case 3:
				transaction.transactionMenu();
				break;
			case 4:
				try {
					con.close();
					sc.close();
					System.out.println("Thank You...");
				} catch (SQLException e) {
					System.out.println(e.getMessage());
				}

				System.exit(0);
			default:
				System.out.println("Invalid Choice...");
			}

		}

	}

}