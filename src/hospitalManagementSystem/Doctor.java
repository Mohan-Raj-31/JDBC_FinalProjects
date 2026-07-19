package hospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Doctor {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Doctor(Connection con) {
		this.con = con;
	}

	public void doctorMenu() {

		while (true) {
			System.out.println("\n========== DOCTOR MANAGEMENT ==========");
			System.out.println("1. Add Doctor");
			System.out.println("2. Update Doctor");
			System.out.println("3. Delete Doctor");
			System.out.println("4. Search Doctor");
			System.out.println("5. View All Doctors");
			System.out.println("6. Count Doctors");
			System.out.println("7. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {
			case 1:
				addDoctor();
				break;

			case 2:
				updateDoctor();
				break;

			case 3:
				deleteDoctor();
				break;

			case 4:
				searchDoctor();
				break;

			case 5:
				viewAllDoctors();
				break;

			case 6:
				countDoctors();
				break;

			case 7:
				return;

			default:
				System.out.println("Invalid Choice.");
			}

		}

	}

	// ---------------------------------------------
	public void addDoctor() {
		sc.nextLine();

		System.out.print("Enter Doctor Name : ");
		String name = sc.nextLine();

		System.out.print("Enter Specialization : ");
		String specialization = sc.nextLine();

		System.out.print("Enter Experience (Years) : ");
		int experience = sc.nextInt();

		System.out.print("Enter Consultation Fee : ");
		double fee = sc.nextDouble();

		String query = "INSERT INTO doctors(doctor_name, specialization, experience, consultation_fee) VALUES(?,?,?,?)";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ps.setString(1, name);
			ps.setString(2, specialization);
			ps.setInt(3, experience);
			ps.setDouble(4, fee);

			int row = ps.executeUpdate();

			if (row > 0) {
				System.out.println("Doctor Added Successfully...");
			} else {
				System.out.println("Failed to Add Doctor.");
			}

			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void updateDoctor() {

		System.out.print("Enter Doctor ID : ");
		int doctorId = sc.nextInt();
		sc.nextLine();

		String checkQuery = "SELECT * FROM doctors WHERE doctor_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, doctorId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				System.out.print("Enter New Doctor Name : ");
				String name = sc.nextLine();

				System.out.print("Enter New Specialization : ");
				String specialization = sc.nextLine();

				System.out.print("Enter New Experience (Years) : ");
				int experience = sc.nextInt();

				System.out.print("Enter New Consultation Fee : ");
				double fee = sc.nextDouble();

				String updateQuery = "UPDATE doctors SET doctor_name=?, specialization=?, experience=?, consultation_fee=? WHERE doctor_id=?";

				PreparedStatement ps = con.prepareStatement(updateQuery);

				ps.setString(1, name);
				ps.setString(2, specialization);
				ps.setInt(3, experience);
				ps.setDouble(4, fee);
				ps.setInt(5, doctorId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Doctor Updated Successfully...");
				} else {
					System.out.println("Failed to Update Doctor.");
				}

				ps.close();

			} else {
				System.out.println("Doctor ID Not Found.");
			}

			rs.close();
			checkPs.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void deleteDoctor() {
		System.out.print("Enter Doctor ID : ");
		int doctorId = sc.nextInt();

		String checkQuery = "SELECT * FROM doctors WHERE doctor_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, doctorId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				String deleteQuery = "DELETE FROM doctors WHERE doctor_id = ?";

				PreparedStatement ps = con.prepareStatement(deleteQuery);
				ps.setInt(1, doctorId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Doctor Deleted Successfully...");
				} else {
					System.out.println("Failed to Delete Doctor.");
				}

				ps.close();

			} else {
				System.out.println("Doctor ID Not Found.");
			}

			rs.close();
			checkPs.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void searchDoctor() {
		System.out.print("Enter Doctor ID : ");
		int doctorId = sc.nextInt();

		String query = "SELECT * FROM doctors WHERE doctor_id = ?";

		try {
			PreparedStatement ps = con.prepareStatement(query);
			ps.setInt(1, doctorId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				System.out.println("\n========== Doctor Details ==========");
				System.out.println("Doctor ID         : " + rs.getInt("doctor_id"));
				System.out.println("Doctor Name       : " + rs.getString("doctor_name"));
				System.out.println("Specialization    : " + rs.getString("specialization"));
				System.out.println("Experience        : " + rs.getInt("experience") + " Years");
				System.out.println("Consultation Fee  : " + rs.getDouble("consultation_fee"));

			} else {
				System.out.println("Doctor ID Not Found.");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void viewAllDoctors() {
		String query = "SELECT * FROM doctors";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {
				System.out.println("No Doctors Found.");
			} else {
				System.out.println(
						"\n=========================================================================================");
				System.out.printf("%-5s %-20s %-20s %-15s %-20s%n", "ID", "Doctor Name", "Specialization", "Experience",
						"Consultation Fee");
				System.out.println(
						"=========================================================================================");

				while (rs.next()) {
					System.out.printf("%-5d %-20s %-20s %-15d %-20.2f%n", rs.getInt("doctor_id"),
							rs.getString("doctor_name"), rs.getString("specialization"), rs.getInt("experience"),
							rs.getDouble("consultation_fee"));
				}

				System.out.println(
						"=========================================================================================");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void countDoctors() {
		String query = "SELECT COUNT(*) FROM doctors";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				System.out.println("Total Doctors : " + rs.getInt(1));
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

}
