package vehicleServiceManagementSystem;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

	static Scanner sc = new Scanner(System.in);

	private static Customer customer;
	private static Vehicle vehicle;
	private static ServiceRecord serviceRecord;

	public static void main(String[] args) {

		Connection con = DatabaseConnection.getConnection();

		if (con == null) {
			System.out.println("Failed to connect to the database.");
			return;
		}

		createTables(con);

		customer = new Customer(con);
		vehicle = new Vehicle(con);
		serviceRecord = new ServiceRecord(con);

		mainMenu(con);

	}

	// -------------------------------------------------------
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

			String vehicleTable = """
					CREATE TABLE IF NOT EXISTS vehicles(
						vehicle_id INT AUTO_INCREMENT PRIMARY KEY,
						customer_id INT NOT NULL,
						vehicle_number VARCHAR(20) NOT NULL UNIQUE,
						vehicle_brand VARCHAR(100) NOT NULL,
						vehicle_type VARCHAR(20) NOT NULL,
						FOREIGN KEY(customer_id)
						REFERENCES customers(customer_id)
						ON DELETE CASCADE
					)
					""";

			String serviceTable = """
					CREATE TABLE IF NOT EXISTS service_records(
						service_id INT AUTO_INCREMENT PRIMARY KEY,
						vehicle_id INT NOT NULL,
						service_date DATE NOT NULL,
						service_charge DECIMAL(10,2) NOT NULL,
						FOREIGN KEY(vehicle_id)
						REFERENCES vehicles(vehicle_id)
						ON DELETE CASCADE
					)
					""";

			Statement st = con.createStatement();

			st.executeUpdate(customerTable);
			st.executeUpdate(vehicleTable);
			st.executeUpdate(serviceTable);

			st.close();

			System.out.println("All Tables Created Successfully...");

		} catch (SQLException e) {

			System.out.println("Error Creating Tables : " + e.getMessage());

		}

	}

	// -------------------------------------------------------
	public static void mainMenu(Connection con) {

		while (true) {

			System.out.println("\n========== VEHICLE SERVICE CENTER ==========");
			System.out.println("1. Customer Management");
			System.out.println("2. Vehicle Management");
			System.out.println("3. Service Management");
			System.out.println("4. Exit");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				customer.customerMenu();
				break;

			case 2:
				vehicle.vehicleMenu();
				break;

			case 3:
				serviceRecord.serviceMenu();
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
				System.out.println("Invalid Choice.");

			}
		}

	}

}