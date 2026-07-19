package hospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Main {

	static Scanner sc = new Scanner(System.in);

	private static Patient patient;
	private static Doctor doctor;
	private static Appointment appointment;
	private static Prescription prescription;

	public static void main(String[] args) {

		Connection con = DatabaseConnection.getConnection();

		if (con == null) {
			System.out.println("Failed to connect to the database.");
			return;
		}

		createTables(con);

		patient = new Patient(con);
		doctor = new Doctor(con);
		appointment = new Appointment(con);
		prescription = new Prescription(con);

		mainMenu(con);
	}

	// -------------------------------------------------------
	public static void createTables(Connection con) {

		try {
			String patientTable = """
					CREATE TABLE IF NOT EXISTS patients(
						patient_id INT AUTO_INCREMENT PRIMARY KEY,
						patient_name VARCHAR(100) NOT NULL,
						mobile VARCHAR(10) NOT NULL UNIQUE,
						email VARCHAR(100) NOT NULL UNIQUE,
						gender VARCHAR(10) NOT NULL,
						age INT NOT NULL,
						address VARCHAR(200) NOT NULL
					)
					""";

			String doctorTable = """
					CREATE TABLE IF NOT EXISTS doctors(
						doctor_id INT AUTO_INCREMENT PRIMARY KEY,
						doctor_name VARCHAR(100) NOT NULL,
						specialization VARCHAR(100) NOT NULL,
						experience INT NOT NULL,
						consultation_fee DECIMAL(10,2) NOT NULL
					)
					""";

			String appointmentTable = """
					CREATE TABLE IF NOT EXISTS appointments(
						appointment_id INT AUTO_INCREMENT PRIMARY KEY,
						patient_id INT NOT NULL,
						doctor_id INT NOT NULL,
						appointment_date DATE NOT NULL,
						status VARCHAR(20) NOT NULL,
						FOREIGN KEY(patient_id)
						REFERENCES patients(patient_id)
						ON DELETE CASCADE,
						FOREIGN KEY(doctor_id)
						REFERENCES doctors(doctor_id)
						ON DELETE CASCADE
					)
					""";

			String prescriptionTable = """
					CREATE TABLE IF NOT EXISTS prescriptions(
						prescription_id INT AUTO_INCREMENT PRIMARY KEY,
						appointment_id INT NOT NULL,
						medicine VARCHAR(200) NOT NULL,
						dosage VARCHAR(100) NOT NULL,
						remarks VARCHAR(300),
						FOREIGN KEY(appointment_id)
						REFERENCES appointments(appointment_id)
						ON DELETE CASCADE
					)
					""";

			Statement st = con.createStatement();

			st.executeUpdate(patientTable);
			st.executeUpdate(doctorTable);
			st.executeUpdate(appointmentTable);
			st.executeUpdate(prescriptionTable);

			st.close();

			System.out.println("All Tables Created Successfully...");

		} catch (SQLException e) {
			System.out.println("Error Creating Tables : " + e.getMessage());
		}

	}

	// -------------------------------------------------------
	public static void mainMenu(Connection con) {

		while (true) {
			System.out.println("\n========== HOSPITAL MANAGEMENT SYSTEM ==========");
			System.out.println("1. Patient Management");
			System.out.println("2. Doctor Management");
			System.out.println("3. Appointment Management");
			System.out.println("4. Prescription Management");
			System.out.println("5. Exit");
			System.out.print("Enter Your Choice : ");

			int choice = sc.nextInt();

			switch (choice) {

			case 1:
				patient.patientMenu();
				break;

			case 2:
				doctor.doctorMenu();
				break;

			case 3:
				appointment.appointmentMenu();
				break;

			case 4:
				prescription.prescriptionMenu();
				break;

			case 5:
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