package vehicleServiceManagementSystem;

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
			System.out.println("2. Add Multiple Customers");
			System.out.println("3. Update Customer");
			System.out.println("4. Delete Customer");
			System.out.println("5. Search Customer By Mobile Number");
			System.out.println("6. Search Customer By Customer Name");
			System.out.println("7. View Latest Registered Customers");
			System.out.println("8. View All Customers");
			System.out.println("9. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				addCustomer();
				break;

			case 2:
				addMultipleCustomers();
				break;

			case 3:
				updateCustomer();
				break;

			case 4:
				deleteCustomer();
				break;

			case 5:
				searchCustomerByMobile();
				break;

			case 6:
				searchCustomerByName();
				break;

			case 7:
				viewLatestCustomers();
				break;

			case 8:
				viewAllCustomers();
				break;

			case 9:
				return;

			default:
				System.out.println("Invalid Choice.");
			}
		}
	}

	// ------------------------------------------------------
	private void addCustomer() {

		sc.nextLine();

		System.out.print("Enter Customer Name : ");
		String customerName = sc.nextLine();

		System.out.print("Enter Mobile Number : ");
		String mobile = sc.nextLine();

		System.out.print("Enter Email : ");
		String email = sc.nextLine();

		System.out.print("Enter Address : ");
		String address = sc.nextLine();

		String query = "INSERT INTO customers(customer_name, mobile, email, address) VALUES(?, ?, ?, ?)";

		try {

			PreparedStatement ps = con.prepareStatement(query);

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
				System.out.println("Mobile Number or Email Already Exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}

	// --------------------------------------------------------------
	private void addMultipleCustomers() {

		System.out.print("How Many Customers Do You Want To Add : ");
		int count = sc.nextInt();

		sc.nextLine();

		String query = "INSERT INTO customers(customer_name, mobile, email, address) VALUES(?, ?, ?, ?)";

		try {

			con.setAutoCommit(false);

			PreparedStatement ps = con.prepareStatement(query);

			for (int i = 1; i <= count; i++) {

				System.out.println("\nEnter Details Of Customer " + i);

				System.out.print("Enter Customer Name : ");
				String customerName = sc.nextLine();

				System.out.print("Enter Mobile Number : ");
				String mobile = sc.nextLine();

				System.out.print("Enter Email : ");
				String email = sc.nextLine();

				System.out.print("Enter Address : ");
				String address = sc.nextLine();

				ps.setString(1, customerName);
				ps.setString(2, mobile);
				ps.setString(3, email);
				ps.setString(4, address);

				ps.addBatch();
			}

			int[] rows = ps.executeBatch();

			con.commit();
			con.setAutoCommit(true);

			System.out.println(rows.length + " Customers Added Successfully...");

			ps.close();

		} catch (SQLException e) {

			try {
				con.rollback();
				con.setAutoCommit(true);
				System.out.println("Transaction Rolled Back.");
			} catch (SQLException ex) {
				System.out.println(ex.getMessage());
			}

			if (e.getErrorCode() == 1062) {
				System.out.println("Duplicate Mobile Number or Email Found.");
			} else {
				System.out.println(e.getMessage());
			}
		}
	}

	// ------------------------------------------------------------------------------------------------------
	private void updateCustomer() {

		System.out.print("Enter Customer ID : ");
		int customerId = sc.nextInt();

		sc.nextLine();

		String checkQuery = "SELECT * FROM customers WHERE customer_id = ?";
		String updateQuery = "UPDATE customers SET customer_name = ?, mobile = ?, email = ?, address = ? WHERE customer_id = ?";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkQuery);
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
			String customerName = sc.nextLine();

			System.out.print("Enter New Mobile Number : ");
			String mobile = sc.nextLine();

			System.out.print("Enter New Email : ");
			String email = sc.nextLine();

			System.out.print("Enter New Address : ");
			String address = sc.nextLine();

			PreparedStatement ps = con.prepareStatement(updateQuery);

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
				System.out.println("Mobile Number or Email Already Exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}

	
	// ---------------------------------------------------------------------------------------------------
	private void deleteCustomer() {

		System.out.print("Enter Customer ID : ");
		int customerId = sc.nextInt();

		String checkQuery = "SELECT * FROM customers WHERE customer_id = ?";
		String deleteQuery = "DELETE FROM customers WHERE customer_id = ?";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkQuery);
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

			PreparedStatement ps = con.prepareStatement(deleteQuery);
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

	
	// ------------------------------------------------------------------------------------------------------------
	private void searchCustomerByMobile() {

		sc.nextLine();

		System.out.print("Enter Mobile Number : ");
		String mobile = sc.nextLine();

		String query = "SELECT * FROM customers WHERE mobile = ?";

		try {

			PreparedStatement ps = con.prepareStatement(query);
			ps.setString(1, mobile);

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
	
	

	// ----------------------------------------------------------------------------------------
	private void searchCustomerByName() {

		sc.nextLine();

		System.out.print("Enter Customer Name : ");
		String customerName = sc.nextLine();

		String query = "SELECT * FROM customers WHERE customer_name LIKE ?";

		try {

			PreparedStatement ps = con.prepareStatement(query);
			ps.setString(1, "%" + customerName + "%");

			ResultSet rs = ps.executeQuery();

			boolean found = false;

			while (rs.next()) {

				found = true;
				printCustomer(rs);
				System.out.println("----------------------------------");

			}

			if (!found) {
				System.out.println("Customer Not Found.");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	
	// -------------------------------------------------------------------------------------------------
	private void viewLatestCustomers() {

		String query = "SELECT * FROM customers ORDER BY customer_id DESC LIMIT 5";

		try {

			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {
				System.out.println("No Customers Found.");
				rs.close();
				ps.close();
				return;
			}

			System.out.println("\n===============================================");
			System.out.println("        LATEST REGISTERED CUSTOMERS");
			System.out.println("===============================================");
			System.out.printf("%-5s %-20s %-12s %-25s %-20s%n",
					"ID", "Name", "Mobile", "Email", "Address");
			System.out.println("--------------------------------------------------------------------------------------------");

			while (rs.next()) {

				System.out.printf("%-5d %-20s %-12s %-25s %-20s%n",
						rs.getInt("customer_id"),
						rs.getString("customer_name"),
						rs.getString("mobile"),
						rs.getString("email"),
						rs.getString("address"));

			}

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	
	// --------------------------------------------------------------------------------------------------------------------
	private void viewAllCustomers() {

		String query = "SELECT * FROM customers";

		try {

			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {

				System.out.println("No Customers Found.");

				rs.close();
				ps.close();
				return;

			}

			System.out.println("\n=================================================================================================================");
			System.out.printf("%-5s %-20s %-15s %-30s %-25s%n",
					"ID", "Customer Name", "Mobile", "Email", "Address");
			System.out.println("=================================================================================================================");

			while (rs.next()) {

				System.out.printf("%-5d %-20s %-15s %-30s %-25s%n",
						rs.getInt("customer_id"),
						rs.getString("customer_name"),
						rs.getString("mobile"),
						rs.getString("email"),
						rs.getString("address"));

			}

			System.out.println("=================================================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}
	
	// -------------------------------------------------------------------------------------
	private void printCustomer(ResultSet rs) throws SQLException {

		System.out.println("\n========== CUSTOMER DETAILS ==========");

		System.out.println("Customer ID   : " + rs.getInt("customer_id"));
		System.out.println("Customer Name : " + rs.getString("customer_name"));
		System.out.println("Mobile Number : " + rs.getString("mobile"));
		System.out.println("Email         : " + rs.getString("email"));
		System.out.println("Address       : " + rs.getString("address"));

	}


}