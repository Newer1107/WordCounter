package servlet;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.StudentDAO;
import model.Student;

/**
 * StudentServlet - Handles student management operations (CREATE, UPDATE, DELETE)
 * 
 * Edge cases handled:
 * - Null parameter values
 * - Empty string handling
 * - Whitespace-only validation
 * - Invalid ID format (non-numeric)
 * - Null name/email parameters
 * - Email regex validation with edge cases
 * - Name character validation
 * - Exception handling for database operations
 * - Proper error forwarding and redirection
 */
@WebServlet("/StudentServlet")
public class StudentServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private StudentDAO dao = new StudentDAO();

	/**
	 * Handle GET requests (delete action)
	 * 
	 * Edge cases:
	 * - Null action parameter
	 * - Null ID parameter
	 * - Invalid ID format (non-numeric)
	 * - Negative ID values
	 */
	protected void doGet(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		try {
			String action = req.getParameter("action");

			// Edge case: Null action validation
			if (action == null) {
				System.out.println("Warning: No action specified");
				res.sendRedirect("ViewStudent.jsp");
				return;
			}

			if ("delete".equals(action)) {
				String idStr = req.getParameter("id");
				
				// Edge case: Null ID parameter
				if (idStr == null || idStr.trim().isEmpty()) {
					System.err.println("Error: ID parameter is missing");
					res.sendRedirect("ViewStudent.jsp");
					return;
				}

				try {
					// Edge case: Invalid ID format (non-numeric)
					int id = Integer.parseInt(idStr.trim());
					
					// Edge case: Validate ID is positive
					if (id <= 0) {
						System.err.println("Error: Invalid ID: " + id);
						res.sendRedirect("ViewStudent.jsp");
						return;
					}
					
					dao.deleteStudent(id);
					res.sendRedirect("ViewStudent.jsp");

				} catch (NumberFormatException e) {
					System.err.println("Error: Invalid ID format: " + idStr);
					res.sendRedirect("ViewStudent.jsp");
				}
			}

		} catch (Exception e) {
			System.err.println("Error in doGet: " + e.getMessage());
			e.printStackTrace();
			res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error occurred");
		}
	}

	/**
	 * Handle POST requests (create and update operations)
	 * 
	 * Edge cases:
	 * - Null name/email parameters
	 * - Empty string handling
	 * - Whitespace-only validation
	 * - Invalid ID format
	 * - Email validation edge cases
	 * - Name character validation
	 * - Exception handling
	 */
	protected void doPost(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		try {
			String action = req.getParameter("action");

			// Edge case: Null action validation
			if (action == null) {
				System.out.println("Warning: No action specified");
				res.sendRedirect("ViewStudent.jsp");
				return;
			}

			if ("update".equals(action)) {
				handleUpdate(req, res);
			} else {
				// Default: CREATE
				handleCreate(req, res);
			}

		} catch (Exception e) {
			System.err.println("Error in doPost: " + e.getMessage());
			e.printStackTrace();
			req.setAttribute("error", "An error occurred while processing your request");
			try {
				RequestDispatcher rd = req.getRequestDispatcher("AddStudent.jsp");
				rd.forward(req, res);
			} catch (Exception innerEx) {
				res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error occurred");
			}
		}
	}

	/**
	 * Handle student update operation
	 * 
	 * Edge cases:
	 * - Null/invalid ID
	 * - Null name/email parameters
	 * - Invalid email format
	 * - Invalid name characters
	 */
	private void handleUpdate(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		String idStr = req.getParameter("id");
		String name = req.getParameter("name");
		String email = req.getParameter("email");

		// Edge case: Null ID parameter
		if (idStr == null || idStr.trim().isEmpty()) {
			System.err.println("Error: ID parameter is missing");
			res.sendRedirect("ViewStudent.jsp");
			return;
		}

		// Edge case: Null name parameter
		if (name == null) {
			req.setAttribute("namee", "Name cannot be null");
			req.setAttribute("emailValue", email != null ? email : "");
			RequestDispatcher rd = req.getRequestDispatcher("editStudent.jsp");
			rd.forward(req, res);
			return;
		}

		// Edge case: Null email parameter
		if (email == null) {
			req.setAttribute("email", "Email cannot be null");
			req.setAttribute("nameValue", name);
			RequestDispatcher rd = req.getRequestDispatcher("editStudent.jsp");
			rd.forward(req, res);
			return;
		}

		try {
			// Edge case: Invalid ID format (non-numeric)
			int id = Integer.parseInt(idStr.trim());

			// Edge case: Validate ID is positive
			if (id <= 0) {
				System.err.println("Error: Invalid ID: " + id);
				res.sendRedirect("ViewStudent.jsp");
				return;
			}

			boolean nameMismatch = false;
			boolean emailMismatch = false;

			// Validate name
			nameMismatch = validateName(name, req, "namee");
			
			// Validate email
			emailMismatch = validateEmail(email, req);

			if (nameMismatch || emailMismatch) {
				req.setAttribute("nameValue", name.trim());
				req.setAttribute("emailValue", email.trim());
				RequestDispatcher rd = req.getRequestDispatcher("editStudent.jsp");
				rd.forward(req, res);
			} else {
				Student s = new Student(name.trim(), email.trim());
				s.setId(id);
				dao.updateStudent(s);
				res.sendRedirect("ViewStudent.jsp");
			}

		} catch (NumberFormatException e) {
			System.err.println("Error: Invalid ID format: " + idStr);
			res.sendRedirect("ViewStudent.jsp");
		}
	}

	/**
	 * Handle student create operation
	 * 
	 * Edge cases:
	 * - Null name/email parameters
	 * - Empty or whitespace-only text
	 * - Invalid email format
	 * - Invalid name characters
	 */
	private void handleCreate(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		String name = req.getParameter("name");
		String email = req.getParameter("email");

		// Edge case: Null name parameter
		if (name == null) {
			req.setAttribute("name", "Name is required");
			req.setAttribute("emailValue", email != null ? email : "");
			RequestDispatcher rd = req.getRequestDispatcher("AddStudent.jsp");
			rd.forward(req, res);
			return;
		}

		// Edge case: Null email parameter
		if (email == null) {
			req.setAttribute("email", "Email is required");
			req.setAttribute("nameValue", name.trim());
			RequestDispatcher rd = req.getRequestDispatcher("AddStudent.jsp");
			rd.forward(req, res);
			return;
		}

		name = name.trim();

		boolean nameMismatch = false;
		boolean emailMismatch = false;

		// Validate name
		nameMismatch = validateName(name, req, "name");
		
		// Validate email
		emailMismatch = validateEmail(email, req);

		if (nameMismatch || emailMismatch) {
			req.setAttribute("nameValue", name);
			req.setAttribute("emailValue", email.trim());
			RequestDispatcher rd = req.getRequestDispatcher("AddStudent.jsp");
			rd.forward(req, res);
		} else {
			Student s = new Student(name, email.trim());
			dao.saveStudent(s);
			res.sendRedirect("ViewStudent.jsp");
		}
	}

	/**
	 * Validate student name
	 * 
	 * Edge cases:
	 * - Empty string
	 * - Whitespace-only string
	 * - Special characters and numbers
	 * - Very long names
	 * 
	 * @param name Name to validate
	 * @param req Request object to set error attribute
	 * @param attributeName Attribute name for error message
	 * @return true if validation fails, false if valid
	 */
	private boolean validateName(String name, HttpServletRequest req, String attributeName) {
		// Edge case: Empty or whitespace-only name
		if (name == null || name.trim().isEmpty()) {
			req.setAttribute(attributeName, "Only spaces not allowed in Name");
			return true;
		}

		// Edge case: Very long name (optional limit)
		if (name.length() > 100) {
			req.setAttribute(attributeName, "Name is too long (maximum 100 characters)");
			return true;
		}

		// Edge case: Validate name contains only letters and spaces
		for (char c : name.toCharArray()) {
			// Edge case: Allow only letters (A-Z, a-z) and spaces
			if (!Character.isLetter(c) && c != ' ') {
				req.setAttribute(attributeName, "Name can contain only letters and spaces");
				return true;
			}
		}

		return false;
	}

	/**
	 * Validate student email
	 * 
	 * Edge cases:
	 * - Null email
	 * - Empty email
	 * - Invalid email format
	 * - Missing @ symbol
	 * - Missing domain extension
	 * - Whitespace in email
	 * 
	 * @param email Email to validate
	 * @param req Request object to set error attribute
	 * @return true if validation fails, false if valid
	 */
	private boolean validateEmail(String email, HttpServletRequest req) {
		// Edge case: Null or empty email
		if (email == null || email.trim().isEmpty()) {
			req.setAttribute("email", "Email is required");
			return true;
		}

		// Edge case: Email with whitespace
		if (email.contains(" ")) {
			req.setAttribute("email", "Email cannot contain spaces");
			return true;
		}

		// Edge case: Very long email (optional limit)
		if (email.length() > 100) {
			req.setAttribute("email", "Email is too long");
			return true;
		}

		// Edge case: Validate email format using regex
		// Pattern: local@domain.extension
		// - local: one or more non-whitespace characters except @
		// - domain: one or more non-whitespace characters except @
		// - extension: at least 2 characters
		if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) {
			req.setAttribute("email", "Invalid email format (example: user@domain.com)");
			return true;
		}

		return false;
	}
}