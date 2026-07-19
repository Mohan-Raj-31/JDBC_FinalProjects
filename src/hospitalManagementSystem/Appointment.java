package hospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Appointment {

	private Connection con;
	private Scanner sc = new Scanner(System.in);

	public Appointment(Connection con) {
		this.con = con;
	}

	public void appointmentMenu() {

		while (true) {

			System.out.println("\n========== APPOINTMENT MANAGEMENT ==========");
			System.out.println("1. Book Appointment");
			System.out.println("2. Update Appointment");
			System.out.println("3. Cancel Appointment");
			System.out.println("4. View All Appointments");
			System.out.println("5. Today's Appointments");
			System.out.println("6. Back");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				bookAppointment();
				break;

			case 2:
				updateAppointment();
				break;

			case 3:
				cancelAppointment();
				break;

			case 4:
				viewAllAppointments();
				break;

			case 5:
				todaysAppointments();
				break;

			case 6:
				return;

			default:
				System.out.println("Invalid Choice.");
			}
		}

	}

	// ---------------------------------------------
	public void bookAppointment() {
		System.out.print("Enter Patient ID : ");
		int patientId = sc.nextInt();

		String patientQuery = "SELECT * FROM patients WHERE patient_id = ?";

		try {
			PreparedStatement patientPs = con.prepareStatement(patientQuery);
			patientPs.setInt(1, patientId);

			ResultSet patientRs = patientPs.executeQuery();

			if (!patientRs.next()) {
				System.out.println("Patient ID Not Found.");

				patientRs.close();
				patientPs.close();
				return;
			}

			System.out.print("Enter Doctor ID : ");
			int doctorId = sc.nextInt();

			String doctorQuery = "SELECT * FROM doctors WHERE doctor_id = ?";

			PreparedStatement doctorPs = con.prepareStatement(doctorQuery);
			doctorPs.setInt(1, doctorId);

			ResultSet doctorRs = doctorPs.executeQuery();

			if (!doctorRs.next()) {
				System.out.println("Doctor ID Not Found.");

				patientRs.close();
				patientPs.close();
				doctorRs.close();
				doctorPs.close();
				return;
			}

			sc.nextLine();

			System.out.print("Enter Appointment Date (YYYY-MM-DD) : ");
			String appointmentDate = sc.nextLine();

			String status = "Booked";

			String insertQuery = "INSERT INTO appointments(patient_id, doctor_id, appointment_date, status) VALUES(?,?,?,?)";

			PreparedStatement insertPs = con.prepareStatement(insertQuery);

			insertPs.setInt(1, patientId);
			insertPs.setInt(2, doctorId);
			insertPs.setString(3, appointmentDate);
			insertPs.setString(4, status);

			int row = insertPs.executeUpdate();

			if (row > 0) {
				System.out.println("Appointment Booked Successfully...");
			} else {
				System.out.println("Failed to Book Appointment.");
			}

			insertPs.close();
			patientRs.close();
			patientPs.close();
			doctorRs.close();
			doctorPs.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void updateAppointment() {
		System.out.print("Enter Appointment ID : ");
		int appointmentId = sc.nextInt();

		String checkAppointment = "SELECT * FROM appointments WHERE appointment_id = ?";

		try {
			PreparedStatement checkPs = con.prepareStatement(checkAppointment);
			checkPs.setInt(1, appointmentId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				System.out.print("Enter New Doctor ID : ");
				int doctorId = sc.nextInt();

				String doctorQuery = "SELECT * FROM doctors WHERE doctor_id = ?";

				PreparedStatement doctorPs = con.prepareStatement(doctorQuery);
				doctorPs.setInt(1, doctorId);

				ResultSet doctorRs = doctorPs.executeQuery();

				if (!doctorRs.next()) {
					System.out.println("Doctor ID Not Found.");

					doctorRs.close();
					doctorPs.close();
					rs.close();
					checkPs.close();
					return;
				}

				sc.nextLine();

				System.out.print("Enter New Appointment Date (YYYY-MM-DD) : ");
				String appointmentDate = sc.nextLine();

				System.out.print("Enter Status (Booked/Completed/Cancelled) : ");
				String status = sc.nextLine();

				String updateQuery = "UPDATE appointments SET doctor_id=?, appointment_date=?, status=? WHERE appointment_id=?";

				PreparedStatement ps = con.prepareStatement(updateQuery);

				ps.setInt(1, doctorId);
				ps.setString(2, appointmentDate);
				ps.setString(3, status);
				ps.setInt(4, appointmentId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Appointment Updated Successfully...");
				} else {
					System.out.println("Failed to Update Appointment.");
				}

				ps.close();
				doctorRs.close();
				doctorPs.close();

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
	public void cancelAppointment() {
		System.out.print("Enter Appointment ID : ");
		int appointmentId = sc.nextInt();

		String checkQuery = "SELECT * FROM appointments WHERE appointment_id = ?";

		try {

			PreparedStatement checkPs = con.prepareStatement(checkQuery);
			checkPs.setInt(1, appointmentId);

			ResultSet rs = checkPs.executeQuery();

			if (rs.next()) {
				String deleteQuery = "DELETE FROM appointments WHERE appointment_id = ?";

				PreparedStatement ps = con.prepareStatement(deleteQuery);
				ps.setInt(1, appointmentId);

				int row = ps.executeUpdate();

				if (row > 0) {
					System.out.println("Appointment Cancelled Successfully...");
				} else {
					System.out.println("Failed to Cancel Appointment.");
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

	// -------------------------------------------------------------------
	public void viewAllAppointments() {

		String query = """
				SELECT a.appointment_id,
					   p.patient_name,
					   d.doctor_name,
					   a.appointment_date,
					   a.status
				FROM appointments a
				JOIN patients p
				ON a.patient_id = p.patient_id
				JOIN doctors d
				ON a.doctor_id = d.doctor_id
				ORDER BY a.appointment_id
				""";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {
				System.out.println("No Appointments Found.");
			} else {
				System.out.println(
						"\n========================================================================================================");
				System.out.printf("%-8s %-20s %-20s %-20s %-15s%n", "App ID", "Patient Name", "Doctor Name",
						"Appointment Date", "Status");
				System.out.println(
						"========================================================================================================");

				while (rs.next()) {
					printAppointment(rs);
				}

				System.out.println(
						"========================================================================================================");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void todaysAppointments() {

		String query = """
				SELECT a.appointment_id,
					   p.patient_name,
					   d.doctor_name,
					   a.appointment_date,
					   a.status
				FROM appointments a
				JOIN patients p
				ON a.patient_id = p.patient_id
				JOIN doctors d
				ON a.doctor_id = d.doctor_id
				WHERE a.appointment_date = CURDATE()
				ORDER BY a.appointment_id
				""";

		try {
			PreparedStatement ps = con.prepareStatement(query);

			ResultSet rs = ps.executeQuery();

			if (!rs.isBeforeFirst()) {
				System.out.println("No Appointments Found For Today.");
			} else {
				System.out.println(
						"\n================================ Today's Appointments ================================");
				System.out.printf("%-8s %-20s %-20s %-20s %-15s%n",
						"App ID", "Patient Name", "Doctor Name", "Appointment Date", "Status");
				System.out.println(
						"======================================================================================");

				while (rs.next()) {
					printAppointment(rs);
				}

				System.out.println(
						"======================================================================================");
			}

			rs.close();
			ps.close();

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}

	// ---------------------------------------------
	public void printAppointment(ResultSet rs) throws SQLException {

		System.out.printf("%-8d %-20s %-20s %-20s %-15s%n",
				rs.getInt("appointment_id"),
				rs.getString("patient_name"),
				rs.getString("doctor_name"),
				rs.getDate("appointment_date"),
				rs.getString("status"));
	}

}
