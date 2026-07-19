package vehicleServiceManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Vehicle {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Vehicle(Connection con) {
		this.con = con;
	}

	public void vehicleMenu() {

		while (true) {

			System.out.println("\n========== VEHICLE MANAGEMENT ==========");
			System.out.println("1. Register Vehicle");
			System.out.println("2. Update Vehicle");
			System.out.println("3. Delete Vehicle");
			System.out.println("4. Search Vehicle By Vehicle Number");
			System.out.println("5. View All Vehicles");
			System.out.println("6. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				registerVehicle();
				break;

			case 2:
				updateVehicle();
				break;

			case 3:
				deleteVehicle();
				break;

			case 4:
				searchVehicle();
				break;

			case 5:
				viewAllVehicles();
				break;

			case 6:
				return;

			default:
				System.out.println("Invalid Choice.");
			}
		}
	}


    // -------------------------------------------------------------------------------
	private void registerVehicle() {

		System.out.print("Enter Customer ID : ");
		int customerId = sc.nextInt();

		sc.nextLine();

		String checkQuery = "SELECT * FROM customers WHERE customer_id = ?";
		String insertQuery = "INSERT INTO vehicles(customer_id, vehicle_number, vehicle_brand, vehicle_type) VALUES(?, ?, ?, ?)";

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

			System.out.print("Enter Vehicle Number : ");
			String vehicleNumber = sc.nextLine();

			System.out.print("Enter Vehicle Brand : ");
			String vehicleBrand = sc.nextLine();

			System.out.println("Select Vehicle Type");
			System.out.println("1. 2 Wheeler");
			System.out.println("2. 4 Wheeler");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			String vehicleType;

			switch (choice) {

			case 1:
				vehicleType = "2 Wheeler";
				break;

			case 2:
				vehicleType = "4 Wheeler";
				break;

			default:
				System.out.println("Invalid Vehicle Type.");
				return;

			}

			PreparedStatement ps = con.prepareStatement(insertQuery);

			ps.setInt(1, customerId);
			ps.setString(2, vehicleNumber);
			ps.setString(3, vehicleBrand);
			ps.setString(4, vehicleType);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Vehicle Registered Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			if (e.getErrorCode() == 1062) {
				System.out.println("Vehicle Number Already Exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}

	// ---------------------------------------------------------------------------------------------
	private void updateVehicle() {

		System.out.print("Enter Vehicle ID : ");
		int vehicleId = sc.nextInt();

		sc.nextLine();

		String checkQuery = "SELECT * FROM vehicles WHERE vehicle_id = ?";
		String updateQuery = "UPDATE vehicles SET vehicle_number = ?, vehicle_brand = ?, vehicle_type = ? WHERE vehicle_id = ?";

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

			System.out.print("Enter New Vehicle Number : ");
			String vehicleNumber = sc.nextLine();

			System.out.print("Enter New Vehicle Brand : ");
			String vehicleBrand = sc.nextLine();

			System.out.println("Select Vehicle Type");
			System.out.println("1. 2 Wheeler");
			System.out.println("2. 4 Wheeler");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			String vehicleType;

			switch (choice) {

			case 1:
				vehicleType = "2 Wheeler";
				break;

			case 2:
				vehicleType = "4 Wheeler";
				break;

			default:
				System.out.println("Invalid Vehicle Type.");
				return;

			}

			PreparedStatement ps = con.prepareStatement(updateQuery);

			ps.setString(1, vehicleNumber);
			ps.setString(2, vehicleBrand);
			ps.setString(3, vehicleType);
			ps.setInt(4, vehicleId);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Vehicle Updated Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			if (e.getErrorCode() == 1062) {
				System.out.println("Vehicle Number Already Exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}
	
	
    // ------------------------------------------------------------------------------------
	private void deleteVehicle() {

		System.out.print("Enter Vehicle ID : ");
		int vehicleId = sc.nextInt();

		String checkQuery = "SELECT * FROM vehicles WHERE vehicle_id = ?";
		String deleteQuery = "DELETE FROM vehicles WHERE vehicle_id = ?";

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

			PreparedStatement ps = con.prepareStatement(deleteQuery);
			ps.setInt(1, vehicleId);

			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Vehicle Deleted Successfully...");
			}

			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	
	// ---------------------------------------------------------------------------
	private void searchVehicle() {

		sc.nextLine();

		System.out.print("Enter Vehicle Number : ");
		String vehicleNumber = sc.nextLine();

		String query = """
				SELECT v.vehicle_id,
				       c.customer_name,
				       v.vehicle_number,
				       v.vehicle_brand,
				       v.vehicle_type
				FROM vehicles v
				JOIN customers c
				ON v.customer_id = c.customer_id
				WHERE v.vehicle_number = ?
				""";

		try {

			PreparedStatement ps = con.prepareStatement(query);
			ps.setString(1, vehicleNumber);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				System.out.println("\n========== VEHICLE DETAILS ==========");

				System.out.println("Vehicle ID     : " + rs.getInt("vehicle_id"));
				System.out.println("Customer Name  : " + rs.getString("customer_name"));
				System.out.println("Vehicle Number : " + rs.getString("vehicle_number"));
				System.out.println("Vehicle Brand  : " + rs.getString("vehicle_brand"));
				System.out.println("Vehicle Type   : " + rs.getString("vehicle_type"));
			} else {

				System.out.println("Vehicle Not Found.");

			}

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

	// -----------------------------------------------------------------------
	private void viewAllVehicles() {

		String query = """
				SELECT v.vehicle_id,
				       c.customer_name,
				       v.vehicle_number,
				       v.vehicle_brand,
				       v.vehicle_type
				FROM vehicles v
				JOIN customers c
				ON v.customer_id = c.customer_id
				ORDER BY v.vehicle_id
				""";

		try {

			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {

				System.out.println("No Vehicles Found.");

				rs.close();
				ps.close();
				return;

			}

			System.out.println("\n================================================================================================");
			System.out.printf("%-5s %-20s %-18s %-20s %-15s%n",
					"ID", "Customer Name", "Vehicle Number", "Vehicle Brand", "Vehicle Type");
			System.out.println("================================================================================================");

			while (rs.next()) {

				System.out.printf("%-5d %-20s %-18s %-20s %-15s%n",
						rs.getInt("vehicle_id"),
						rs.getString("customer_name"),
						rs.getString("vehicle_number"),
						rs.getString("vehicle_brand"),
						rs.getString("vehicle_type"));

			}

			System.out.println("================================================================================================");

			rs.close();
			ps.close();

		} catch (SQLException e) {

			System.out.println(e.getMessage());

		}

	}

}