package vehicleServiceManagementSystem;

import java.sql.*;

public class DatabaseConnection {

	private static final String URL = "jdbc:mysql://localhost:3306/";
	private static final String DATABASE = "vehicle_service_management_jdbc";
	private static final String USERNAME = "root";
	private static final String PASSWORD = "Root";

	public static Connection getConnection() {

		Connection con = null;

		try {
			con = DriverManager.getConnection(URL, USERNAME, PASSWORD);

			Statement st = con.createStatement();
			st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE);

			st.close();
			con.close();

			return DriverManager.getConnection(URL + DATABASE, USERNAME, PASSWORD);

		} catch (SQLException e) {
			System.out.println("Connection Failed : " + e.getMessage());
		}

		return null;
	}

}