package bankingManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Customer {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Customer(Connection con) {
		this.con = con;
	}

	public void customerMenu() {

		while (true) {
			System.out.println("\n========== CUSTOMER MANAGEMENT ==========");
			System.out.println("1. Add Customer");
			System.out.println("2. Update Customer");
			System.out.println("3. Delete Customer");
			System.out.println("4. Search Customer");
			System.out.println("5. View All Customers");
			System.out.println("6. Count Customers");
			System.out.println("7. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				addCustomer();
				break;

			case 2:
				updateCustomer();
				break;

			case 3:
				deleteCustomer();
				break;

			case 4:
				searchCustomer();
				break;

			case 5:
				viewAllCustomers();
				break;

			case 6:
				countCustomers();
				break;

			case 7:
				return;

			default:

				System.out.println("Invalid Choice...");
			}

		}
	}

	// -------------------------------------------------------------------
	public void addCustomer() {

		sc.nextLine();

		System.out.print("Enter Customer Name : ");
		String customerName = sc.nextLine().trim();

		System.out.print("Enter Mobile Number : ");
		String mobile = sc.nextLine().trim();

		System.out.print("Enter Email : ");
		String email = sc.nextLine().trim();

		System.out.print("Enter Address : ");
		String address = sc.nextLine().trim();

		if (customerName.isEmpty()) {
			System.out.println("Customer Name cannot be empty.");
			return;
		}

		if (!mobile.matches("\\d{10}")) {
			System.out.println("Invalid Mobile Number.");
			return;
		}

		if (!email.contains("@")) {
			System.out.println("Invalid Email.");
			return;
		}

		if (address.isEmpty()) {
			System.out.println("Address cannot be empty.");
			return;
		}

		String sql = """
				INSERT INTO customers
				(customer_name, mobile, email, address)
				VALUES (?, ?, ?, ?)
				""";

		try {

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setString(1, customerName);
			ps.setString(2, mobile);
			ps.setString(3, email);
			ps.setString(4, address);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Customer Added Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			if (e.getErrorCode() == 1062) {
				System.out.println("Mobile Number or Email already exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}

	// ---------------------------------------------
	public void updateCustomer() {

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

			System.out.print("Enter New Customer Name : ");
			String customerName = sc.nextLine().trim();

			System.out.print("Enter New Mobile Number : ");
			String mobile = sc.nextLine().trim();

			System.out.print("Enter New Email : ");
			String email = sc.nextLine().trim();

			System.out.print("Enter New Address : ");
			String address = sc.nextLine().trim();

			String updateSql = """
					UPDATE customers
					SET customer_name = ?, mobile = ?, email = ?, address = ?
					WHERE customer_id = ?
					""";

			PreparedStatement ps = con.prepareStatement(updateSql);

			ps.setString(1, customerName);
			ps.setString(2, mobile);
			ps.setString(3, email);
			ps.setString(4, address);
			ps.setInt(5, customerId);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Customer Updated Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			if (e.getErrorCode() == 1062) {
				System.out.println("Mobile Number or Email already exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}

	// ----------------------------------------------------
	public void deleteCustomer() {

		System.out.print("Enter Customer ID : ");
		int customerId = sc.nextInt();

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

			String deleteSql = "DELETE FROM customers WHERE customer_id = ?";

			PreparedStatement ps = con.prepareStatement(deleteSql);

			ps.setInt(1, customerId);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Customer Deleted Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// --------------------------------------------------
	public void searchCustomer() {

		System.out.print("Enter Customer ID : ");
		int customerId = sc.nextInt();

		String sql = "SELECT * FROM customers WHERE customer_id = ?";

		try {
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, customerId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				printCustomer(rs);
			} else {
				System.out.println("Customer Not Found.");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ----------------------------------------------------------------
	public void viewAllCustomers() {

		String sql = "SELECT * FROM customers";

		try {

			PreparedStatement ps = con.prepareStatement(sql);

			ResultSet rs = ps.executeQuery();

			boolean found = false;
			
			System.out.println("\n=========================================================================================================");
			System.out.printf("%-5s %-20s %-15s %-30s %-25s%n",
					"ID", "Customer Name", "Mobile", "Email", "Address");
			System.out.println("---------------------------------------------------------------------------------------------------------");

			while (rs.next()) {

				found = true;
				printCustomer(rs);

			}

			if (!found) {
				System.out.println("No Customers Found.");
			}
			
			System.out.println("=========================================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// --------------------------------------------------
	public void countCustomers() {
		String sql = "SELECT COUNT(*) AS total FROM customers";

		try {
			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				System.out.println("Total Customers : " + rs.getInt("total"));
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ------------------------------------------------------------------------------------
	private void printCustomer(ResultSet rs) throws SQLException {

		System.out.printf("%-5d %-20s %-15s %-30s %-25s%n",
				rs.getInt("customer_id"),
				rs.getString("customer_name"),
				rs.getString("mobile"),
				rs.getString("email"),
				rs.getString("address"));

	}

}
