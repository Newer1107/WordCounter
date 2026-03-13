package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

	private static final String URL = "jdbc:mysql://deb2:3306/text?useSSL=false&serverTimezone=UTC";
	private static final String USER = "root";
	private static final String PASSWORD = "rooor";

	/**
	 * Get a database connection with proper error handling
	 * 
	 * Edge cases handled:
	 * - Null connection check
	 * - Driver not found exception
	 * - Connection timeout
	 * - Invalid credentials
	 * - Database unreachable
	 * 
	 * @return Connection object or null if connection fails
	 */
	public static Connection getConnection() {
		Connection con = null;
		try {
			// Load MySQL JDBC Driver
			Class.forName("com.mysql.cj.jdbc.Driver");
			con = DriverManager.getConnection(URL, USER, PASSWORD);
			
			// Validate connection is actually valid
			if (con != null && !con.isClosed()) {
				System.out.println("DB Connected Successfully");
				return con;
			}
		} catch (ClassNotFoundException e) {
			System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
			e.printStackTrace();
		} catch (SQLException e) {
			System.err.println("Failed to connect to database: " + e.getMessage());
			System.err.println("Possible causes: Invalid URL, credentials, or database is down");
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while connecting to database: " + e.getMessage());
			e.printStackTrace();
		}
		
		System.err.println("Database connection returned null - returning null safely");
		return con;
	}
}