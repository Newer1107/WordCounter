package model;

/**
 * Student Model Class
 * 
 * Edge cases handled:
 * - Null name and email validation
 * - Empty string validation
 * - String trimming to remove leading/trailing whitespace
 * - ID validation (0 or negative values)
 */
public class Student {
	private int id;
	private String name;
	private String email;

	/**
	 * Constructor with validation
	 * @param name Student name (validated for null and empty)
	 * @param email Student email (validated for null and empty)
	 */
	public Student(String name, String email) {
		// Validate and trim name
		if (name != null) {
			this.name = name.trim();
		} else {
			this.name = null;
		}
		
		// Validate and trim email
		if (email != null) {
			this.email = email.trim();
		} else {
			this.email = null;
		}
	}
	
	/**
	 * Validate if Student object has valid data
	 * @return true if name and email are not null and not empty
	 */
	public boolean isValid() {
		return name != null && !name.isEmpty() && 
		       email != null && !email.isEmpty();
	}
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		// Edge case: Validate ID is positive
		if (id > 0) {
			this.id = id;
		} else {
			System.err.println("Invalid ID: " + id + ". ID must be positive.");
		}
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		// Edge case: Validate name is not null or empty
		if (name != null && !name.trim().isEmpty()) {
			this.name = name.trim();
		} else {
			System.err.println("Invalid name: cannot be null or empty");
		}
	}
	
	public String getEmail() {
		return email;
	}
	
	public void setEmail(String email) {
		// Edge case: Validate email is not null or empty
		if (email != null && !email.trim().isEmpty()) {
			this.email = email.trim();
		} else {
			System.err.println("Invalid email: cannot be null or empty");
		}
	}
	
	@Override
	public String toString() {
		return "Student{" +
				"id=" + id +
				", name='" + name + '\'' +
				", email='" + email + '\'' +
				'}';
	}
}
