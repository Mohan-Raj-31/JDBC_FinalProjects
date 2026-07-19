package hospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Patient {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Patient(Connection con) {
		this.con = con;
	}

	public void patientMenu() {

		while (true) {
			System.out.println("\n========== PATIENT MANAGEMENT ==========");
			System.out.println("1. Add Patient");
			System.out.println("2. Update Patient");
			System.out.println("3. Delete Patient");
			System.out.println("4. Search Patient By Mobile Number");
			System.out.println("5. View All Patients");
			System.out.println("6. Count Patients");
			System.out.println("7. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				addPatient();
				break;

			case 2:
				updatePatient();
				break;

			case 3:
				deletePatient();
				break;

			case 4:
				searchPatient();
				break;

			case 5:
				viewAllPatients();
				break;

			case 6:
				countPatients();
				break;

			case 7:
				return;

			default:
				System.out.println("Invalid Choice.");
			}

		}
	}
	

	// ---------------------------------------------------------------------------
	public void addPatient() {

		sc.nextLine();

		System.out.print("Enter Patient Name : ");
		String name = sc.nextLine();

		System.out.print("Enter Mobile Number : ");
		String mobile = sc.nextLine();

		System.out.print("Enter Email : ");
		String email = sc.nextLine();

		System.out.print("Enter Gender (Male/Female) : ");
		String gender = sc.nextLine();

		System.out.print("Enter Age : ");
		int age = sc.nextInt();
		sc.nextLine();

		System.out.print("Enter Address : ");
		String address = sc.nextLine();

		String query = "INSERT INTO patients(patient_name, mobile, email, gender, age, address) VALUES(?,?,?,?,?,?)";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ps.setString(1, name);
			ps.setString(2, mobile);
			ps.setString(3, email);
			ps.setString(4, gender);
			ps.setInt(5, age);
			ps.setString(6, address);

			int row = ps.executeUpdate();

			if (row > 0) {
				System.out.println("Patient Added Successfully...");
			} else {
				System.out.println("Failed to Add Patient.");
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


	// ---------------------------------------------
	public void updatePatient() {

		System.out.print("Enter Patient ID : ");
		int patientId = sc.nextInt();
		sc.nextLine();

		String checkQuery = "SELECT * FROM patients WHERE patient_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, patientId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				System.out.print("Enter New Patient Name : ");
				String name = sc.nextLine();

				System.out.print("Enter New Mobile Number : ");
				String mobile = sc.nextLine();

				System.out.print("Enter New Email : ");
				String email = sc.nextLine();

				System.out.print("Enter New Gender : ");
				String gender = sc.nextLine();

				System.out.print("Enter New Age : ");
				int age = sc.nextInt();
				sc.nextLine();

				System.out.print("Enter New Address : ");
				String address = sc.nextLine();

				String updateQuery = "UPDATE patients SET patient_name=?, mobile=?, email=?, gender=?, age=?, address=? WHERE patient_id=?";

				PreparedStatement ps = con.prepareStatement(updateQuery);

				ps.setString(1, name);
				ps.setString(2, mobile);
				ps.setString(3, email);
				ps.setString(4, gender);
				ps.setInt(5, age);
				ps.setString(6, address);
				ps.setInt(7, patientId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Patient Updated Successfully...");
				} else {
					System.out.println("Failed to Update Patient.");
				}

				ps.close();

			} else {
				System.out.println("Patient ID Not Found.");
			}

			rs.close();
			checkPs.close();

		} catch (SQLException e) {

			if (e.getErrorCode() == 1062) {
				System.out.println("Mobile Number or Email Already Exists.");
			} else {
				System.out.println(e.getMessage());
			}

		}

	}


	// ---------------------------------------------
	public void deletePatient() {

		System.out.print("Enter Patient ID : ");
		int patientId = sc.nextInt();

		String checkQuery = "SELECT * FROM patients WHERE patient_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, patientId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {

				String deleteQuery = "DELETE FROM patients WHERE patient_id = ?";

				PreparedStatement ps = con.prepareStatement(deleteQuery);
				ps.setInt(1, patientId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Patient Deleted Successfully...");
				} else {
					System.out.println("Failed to Delete Patient.");
				}

				ps.close();

			} else {
				System.out.println("Patient ID Not Found.");
			}

			rs.close();
			checkPs.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}


	// ---------------------------------------------
	public void searchPatient() {

		sc.nextLine();

		System.out.print("Enter Mobile Number : ");
		String mobile = sc.nextLine();

		String query = "SELECT * FROM patients WHERE mobile = ?";

		try {
			PreparedStatement ps = con.prepareStatement(query);
			ps.setString(1, mobile);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				System.out.println("\n========== Patient Details ==========");
				System.out.println("Patient ID      : " + rs.getInt("patient_id"));
				System.out.println("Patient Name    : " + rs.getString("patient_name"));
				System.out.println("Mobile Number   : " + rs.getString("mobile"));
				System.out.println("Email           : " + rs.getString("email"));
				System.out.println("Gender          : " + rs.getString("gender"));
				System.out.println("Age             : " + rs.getInt("age"));
				System.out.println("Address         : " + rs.getString("address"));

			} else {
				System.out.println("Patient Not Found.");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void viewAllPatients() {

		String query = "SELECT * FROM patients";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {
				System.out.println("No Patients Found.");
			} else {

				System.out.println("\n====================================================================================================================");
				System.out.printf("%-5s %-20s %-12s %-25s %-10s %-5s %-25s%n",
						"ID", "Patient Name", "Mobile", "Email", "Gender", "Age", "Address");
				System.out.println("====================================================================================================================");

				while (rs.next()) {
					System.out.printf("%-5d %-20s %-12s %-25s %-10s %-5d %-25s%n",
							rs.getInt("patient_id"),
							rs.getString("patient_name"),
							rs.getString("mobile"),
							rs.getString("email"),
							rs.getString("gender"),
							rs.getInt("age"),
							rs.getString("address"));
				}

				System.out.println("====================================================================================================================");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	
	// ---------------------------------------------
	public void countPatients() {

		String query = "SELECT COUNT(*) FROM patients";

		try {
			PreparedStatement ps = con.prepareStatement(query);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				System.out.println("Total Patients : " + rs.getInt(1));
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}
	
}