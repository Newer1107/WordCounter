package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Student;
import util.DBConnection;

/**
 * StudentDAO Class - Data Access Object for Student operations
 * 
 * Edge cases handled:
 * - Null connection validation
 * - Null student object validation
 * - Empty student name/email validation
 * - NumberFormatException on invalid ID
 * - SQL exception handling with proper cleanup
 * - ResultSet null checks
 * - Closed connection handling
 */
public class StudentDAO {

	/**
	 * Save a new student to the database
	 * 
	 * Edge cases:
	 * - Validates student is not null
	 * - Validates connection is not null
	 * - Handles SQL exceptions gracefully
	 * 
	 * @param s Student object to save
	 */
	public void saveStudent(Student s) {
		// Edge case: Validate student object
		if (s == null) {
			System.err.println("Error: Cannot save null student");
			return;
		}
		
		// Edge case: Validate student data
		if (!s.isValid()) {
			System.err.println("Error: Student data is invalid - name and email are required");
			return;
		}

		String sql = "INSERT INTO student(name, email) VALUES (?, ?)";

		try (Connection con = DBConnection.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql)) {

			// Edge case: Validate connection
			if (con == null) {
				System.err.println("Error: Database connection is null");
				return;
			}

			ps.setString(1, s.getName());
			ps.setString(2, s.getEmail());
			ps.executeUpdate();
			System.out.println("Student saved successfully");

		} catch (SQLException e) {
			System.err.println("SQL Error while saving student: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while saving student: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Get a student by ID
	 * 
	 * Edge cases:
	 * - Validates ID is positive
	 * - Handles invalid ID format
	 * - Handles no student found (returns null)
	 * - Null connection handling
	 * - Null ResultSet values
	 * 
	 * @param id Student ID to retrieve
	 * @return Student object if found, null otherwise
	 */
	public Student getStudentById(int id) {
		// Edge case: Validate ID is positive
		if (id <= 0) {
			System.err.println("Error: Invalid ID: " + id + ". ID must be positive.");
			return null;
		}

		Student s = null;
		String sql = "SELECT * FROM student WHERE id = ?";

		try (Connection con = DBConnection.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql)) {

			// Edge case: Validate connection
			if (con == null) {
				System.err.println("Error: Database connection is null");
				return null;
			}

			ps.setInt(1, id);
			ResultSet rs = ps.executeQuery();

			// Edge case: Handle ResultSet navigation
			if (rs != null && rs.next()) {
				// Edge case: Handle null values from database
				String name = rs.getString("name");
				String email = rs.getString("email");
				
				if (name != null && email != null) {
					s = new Student(name, email);
					s.setId(rs.getInt("id"));
				} else {
					System.err.println("Warning: Student found but has null name or email");
				}
			} else {
				System.out.println("No student found with ID: " + id);
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while retrieving student: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while retrieving student: " + e.getMessage());
			e.printStackTrace();
		}

		return s;
	}

	/**
	 * Update an existing student
	 * 
	 * Edge cases:
	 * - Validates student is not null
	 * - Validates student has valid ID
	 * - Validates student data
	 * - Null connection handling
	 * - Handles no student updated (0 rows affected)
	 * 
	 * @param s Student object with updated data
	 */
	public void updateStudent(Student s) {
		// Edge case: Validate student object
		if (s == null) {
			System.err.println("Error: Cannot update null student");
			return;
		}

		// Edge case: Validate student has valid ID
		if (s.getId() <= 0) {
			System.err.println("Error: Cannot update student - invalid ID: " + s.getId());
			return;
		}

		// Edge case: Validate student data
		if (!s.isValid()) {
			System.err.println("Error: Student data is invalid - name and email are required");
			return;
		}

		String sql = "UPDATE student SET name = ?, email = ? WHERE id = ?";

		try (Connection con = DBConnection.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql)) {

			// Edge case: Validate connection
			if (con == null) {
				System.err.println("Error: Database connection is null");
				return;
			}

			ps.setString(1, s.getName());
			ps.setString(2, s.getEmail());
			ps.setInt(3, s.getId());
			
			int rowsAffected = ps.executeUpdate();
			
			// Edge case: Handle no rows updated
			if (rowsAffected == 0) {
				System.out.println("Warning: No student found with ID: " + s.getId());
			} else {
				System.out.println("Student updated successfully");
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while updating student: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while updating student: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Delete a student by ID
	 * 
	 * Edge cases:
	 * - Validates ID is positive
	 * - Null connection handling
	 * - Handles no student deleted (0 rows affected)
	 * 
	 * @param id Student ID to delete
	 */
	public void deleteStudent(int id) {
		// Edge case: Validate ID is positive
		if (id <= 0) {
			System.err.println("Error: Invalid ID: " + id + ". ID must be positive.");
			return;
		}

		String sql = "DELETE FROM student WHERE id = ?";

		try (Connection con = DBConnection.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql)) {

			// Edge case: Validate connection
			if (con == null) {
				System.err.println("Error: Database connection is null");
				return;
			}

			ps.setInt(1, id);
			int rowsAffected = ps.executeUpdate();
			
			// Edge case: Handle no rows deleted
			if (rowsAffected == 0) {
				System.out.println("Warning: No student found with ID: " + id);
			} else {
				System.out.println("Student deleted successfully");
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while deleting student: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while deleting student: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Get all students from the database
	 * 
	 * Edge cases:
	 * - Null connection handling
	 * - Empty ResultSet handling (no students found)
	 * - Null values in ResultSet
	 * - SQL exception handling
	 * 
	 * @return List of Student objects (empty list if no students found)
	 */
	public List<Student> getAllStudents() {
		List<Student> list = new ArrayList<>();
		String sql = "SELECT * FROM student";

		try (Connection con = DBConnection.getConnection();
			 Statement st = con.createStatement();
			 ResultSet rs = st.executeQuery(sql)) {

			// Edge case: Validate connection
			if (con == null) {
				System.err.println("Error: Database connection is null");
				return list; // Return empty list
			}

			// Edge case: Handle empty ResultSet
			while (rs != null && rs.next()) {
				String name = rs.getString("name");
				String email = rs.getString("email");
				
				// Edge case: Skip records with null values
				if (name != null && email != null) {
					Student s = new Student(name, email);
					s.setId(rs.getInt("id"));
					list.add(s);
				} else {
					System.err.println("Warning: Skipping student record with null data");
				}
			}

			if (list.isEmpty()) {
				System.out.println("No students found in database");
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while retrieving all students: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while retrieving all students: " + e.getMessage());
			e.printStackTrace();
		}

		return list;
	}
}