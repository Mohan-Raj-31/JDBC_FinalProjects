package hospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Prescription {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Prescription(Connection con) {
		this.con = con;
	}

	public void prescriptionMenu() {

		while (true) {

			System.out.println("\n========== PRESCRIPTION MANAGEMENT ==========");
			System.out.println("1. Add Prescription");
			System.out.println("2. Update Prescription");
			System.out.println("3. View All Prescriptions");
			System.out.println("4. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				addPrescription();
				break;

			case 2:
				updatePrescription();
				break;

			case 3:
				viewAllPrescriptions();
				break;

			case 4:
				return;

			default:
				System.out.println("Invalid Choice.");
			}

		}
	}
	
	// ---------------------------------------------
	public void addPrescription() {

		System.out.print("Enter Appointment ID : ");
		int appointmentId = sc.nextInt();
		sc.nextLine();

		String checkQuery = "SELECT * FROM appointments WHERE appointment_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, appointmentId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				System.out.print("Enter Medicine : ");
				String medicine = sc.nextLine();

				System.out.print("Enter Dosage : ");
				String dosage = sc.nextLine();

				System.out.print("Enter Remarks : ");
				String remarks = sc.nextLine();

				String insertQuery = "INSERT INTO prescriptions(appointment_id, medicine, dosage, remarks) VALUES(?,?,?,?)";

				PreparedStatement ps = con.prepareStatement(insertQuery);

				ps.setInt(1, appointmentId);
				ps.setString(2, medicine);
				ps.setString(3, dosage);
				ps.setString(4, remarks);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Prescription Added Successfully...");
				} else {
					System.out.println("Failed to Add Prescription.");
				}
				ps.close();

			} else {
				System.out.println("Appointment ID Not Found.");
			}

			rs.close();
			checkPs.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void updatePrescription() {

		System.out.print("Enter Prescription ID : ");
		int prescriptionId = sc.nextInt();
		sc.nextLine();

		String checkQuery = "SELECT * FROM prescriptions WHERE prescription_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, prescriptionId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				System.out.print("Enter New Medicine : ");
				String medicine = sc.nextLine();

				System.out.print("Enter New Dosage : ");
				String dosage = sc.nextLine();

				System.out.print("Enter New Remarks : ");
				String remarks = sc.nextLine();

				String updateQuery = "UPDATE prescriptions SET medicine=?, dosage=?, remarks=? WHERE prescription_id=?";

				PreparedStatement ps = con.prepareStatement(updateQuery);

				ps.setString(1, medicine);
				ps.setString(2, dosage);
				ps.setString(3, remarks);
				ps.setInt(4, prescriptionId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Prescription Updated Successfully...");
				} else {
					System.out.println("Failed to Update Prescription.");
				}

				ps.close();

			} else {
				System.out.println("Prescription ID Not Found.");
			}

			rs.close();
			checkPs.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// ---------------------------------------------
	public void viewAllPrescriptions() {
		String query = """
				SELECT pr.prescription_id,
					   p.patient_name,
					   d.doctor_name,
					   pr.medicine,
					   pr.dosage,
					   pr.remarks
				FROM prescriptions pr
				JOIN appointments a
				ON pr.appointment_id = a.appointment_id
				JOIN patients p
				ON a.patient_id = p.patient_id
				JOIN doctors d
				ON a.doctor_id = d.doctor_id
				ORDER BY pr.prescription_id
				""";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {
				System.out.println("No Prescriptions Found.");
			} else {
				System.out.println("\n==================================================================================================================================");
				System.out.printf("%-5s %-20s %-20s %-20s %-25s %-30s%n",
						"ID", "Patient Name", "Doctor Name", "Medicine", "Dosage", "Remarks");
				System.out.println("==================================================================================================================================");

				while (rs.next()) {
					System.out.printf("%-5d %-20s %-20s %-20s %-25s %-30s%n",
							rs.getInt("prescription_id"),
							rs.getString("patient_name"),
							rs.getString("doctor_name"),
							rs.getString("medicine"),
							rs.getString("dosage"),
							rs.getString("remarks"));
				}

				System.out.println("==================================================================================================================================");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}
	
	
}
