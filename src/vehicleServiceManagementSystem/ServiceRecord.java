package vehicleServiceManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class ServiceRecord {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public ServiceRecord(Connection con) {
		this.con = con;
	}

	public void serviceMenu() {

		while (true) {

			System.out.println("\n========== SERVICE MANAGEMENT ==========");
			System.out.println("1. Book Service");
			System.out.println("2. Service History");
			System.out.println("3. View All Service Records");
			System.out.println("4. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				bookService();
				break;

			case 2:
				serviceHistory();
				break;

			case 3:
				viewAllServiceRecords();
				break;

			case 4:
				return;

			default:
				System.out.println("Invalid Choice.");
			}
		}
	}

	// --------------------------------------------------------------------
	private void bookService() {

		System.out.print("Enter Vehicle ID : ");
		int vehicleId = sc.nextInt();

		String checkQuery = "SELECT * FROM vehicles WHERE vehicle_id = ?";
		String insertQuery = "INSERT INTO service_records(vehicle_id, service_date, service_charge) VALUES(?, CURDATE(), ?)";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, vehicleId);

			ResultSet rs = checkPs.executeQuery();

			if (!rs.next()) {

				System.out.println("Vehicle Not Found.");

				rs.close();
				checkPs.close();
				return;
			}

			rs.close();
			checkPs.close();

			System.out.print("Enter Service Charge : ");
			double serviceCharge = sc.nextDouble();

			PreparedStatement ps = con.prepareStatement(insertQuery);

			ps.setInt(1, vehicleId);
			ps.setDouble(2, serviceCharge);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Service Booked Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// ---------------------------------------------------------------------------------
	private void serviceHistory() {

		sc.nextLine();

		System.out.print("Enter Vehicle Number : ");
		String vehicleNumber = sc.nextLine();

		String query = """
				SELECT s.service_id,
					   c.customer_name,
					   v.vehicle_number,
					   v.vehicle_brand,
					   v.vehicle_type,
					   s.service_date,
					   s.service_charge
				FROM service_records s
				JOIN vehicles v
				ON s.vehicle_id = v.vehicle_id
				JOIN customers c
				ON v.customer_id = c.customer_id
				WHERE v.vehicle_number = ?
				ORDER BY s.service_date DESC
				""";

		try {

			PreparedStatement ps = con.prepareStatement(query);
			ps.setString(1, vehicleNumber);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {

				System.out.println("No Service History Found.");

				rs.close();
				ps.close();
				return;

			}

			System.out.println(
					"\n==============================================================================================================================");
			System.out.printf("%-5s %-20s %-18s %-18s %-15s %-15s %-15s%n", "ID", "Customer Name", "Vehicle Number",
					"Vehicle Brand", "Vehicle Type", "Service Date", "Charge");
			System.out.println(
					"==============================================================================================================================");

			while (rs.next()) {

				System.out.printf("%-5d %-20s %-18s %-18s %-15s %-15s %-15.2f%n", rs.getInt("service_id"),
						rs.getString("customer_name"), rs.getString("vehicle_number"), rs.getString("vehicle_brand"),
						rs.getString("vehicle_type"), rs.getDate("service_date"), rs.getDouble("service_charge"));

			}

			System.out.println(
					"==============================================================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// ---------------------------------------------------------------------
	private void viewAllServiceRecords() {

		String query = """
				SELECT s.service_id,
					   c.customer_name,
					   v.vehicle_number,
					   v.vehicle_brand,
					   v.vehicle_type,
					   s.service_date,
					   s.service_charge
				FROM service_records s
				JOIN vehicles v
				ON s.vehicle_id = v.vehicle_id
				JOIN customers c
				ON v.customer_id = c.customer_id
				ORDER BY s.service_id
				""";

		try {

			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {

				System.out.println("No Service Records Found.");

				rs.close();
				ps.close();
				return;

			}

			System.out.println(
					"\n==============================================================================================================================");
			System.out.printf("%-5s %-20s %-18s %-18s %-15s %-15s %-15s%n", "ID", "Customer Name", "Vehicle Number",
					"Vehicle Brand", "Vehicle Type", "Service Date", "Charge");
			System.out.println(
					"==============================================================================================================================");

			while (rs.next()) {

				System.out.printf("%-5d %-20s %-18s %-18s %-15s %-15s %-15.2f%n", rs.getInt("service_id"),
						rs.getString("customer_name"), rs.getString("vehicle_number"), rs.getString("vehicle_brand"),
						rs.getString("vehicle_type"), rs.getDate("service_date"), rs.getDouble("service_charge"));

			}

			System.out.println(
					"==============================================================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

}