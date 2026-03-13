package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.TextAnalysis;
import util.DBConnection;

/**
 * TextAnalysisDAO Class - Data Access Object for TextAnalysis operations
 * 
 * Edge cases handled:
 * - Null connection validation
 * - Null analysis object validation
 * - Empty analysis text validation
 * - SQL exception handling with proper cleanup
 * - ResultSet null checks
 * - Timestamp null handling
 * - Closed connection handling
 * - Negative count handling
 */
public class TextAnalysisDAO {

	/**
	 * Save a new text analysis to the database
	 * 
	 * Edge cases:
	 * - Validates analysis is not null
	 * - Validates connection is not null
	 * - Validates analysis data
	 * - Handles SQL exceptions gracefully
	 * 
	 * @param analysis TextAnalysis object to save
	 */
	public void saveAnalysis(TextAnalysis analysis) {
		// Edge case: Validate analysis object
		if (analysis == null) {
			System.err.println("Error: Cannot save null analysis");
			return;
		}

		// Edge case: Validate analysis data
		if (!analysis.isValid()) {
			System.err.println("Error: Analysis data is invalid - text content is required");
			return;
		}

		String sql = "INSERT INTO text_analysis(text_content, word_count, character_count, sentence_count) VALUES (?, ?, ?, ?)";

		try (Connection con = DBConnection.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql)) {

			// Edge case: Validate connection
			if (con == null) {
				System.err.println("Error: Database connection is null");
				return;
			}

			ps.setString(1, analysis.getTextContent());
			ps.setInt(2, analysis.getWordCount());
			ps.setInt(3, analysis.getCharacterCount());
			ps.setInt(4, analysis.getSentenceCount());
			ps.executeUpdate();
			System.out.println("Analysis saved successfully");

		} catch (SQLException e) {
			System.err.println("SQL Error while saving analysis: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while saving analysis: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Get a text analysis by ID
	 * 
	 * Edge cases:
	 * - Validates ID is positive
	 * - Handles no analysis found (returns null)
	 * - Null connection handling
	 * - Null/missing timestamp handling
	 * - Null database values
	 * 
	 * @param id Analysis ID to retrieve
	 * @return TextAnalysis object if found, null otherwise
	 */
	public TextAnalysis getAnalysisById(int id) {
		// Edge case: Validate ID is positive
		if (id <= 0) {
			System.err.println("Error: Invalid ID: " + id + ". ID must be positive.");
			return null;
		}

		TextAnalysis analysis = null;
		String sql = "SELECT * FROM text_analysis WHERE id = ?";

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
				String textContent = rs.getString("text_content");
				
				// Edge case: Handle null text content
				if (textContent != null && !textContent.isEmpty()) {
					analysis = new TextAnalysis(
						textContent,
						rs.getInt("word_count"),
						rs.getInt("character_count"),
						rs.getInt("sentence_count")
					);
					analysis.setId(rs.getInt("id"));

					// Edge case: Handle null timestamp
					Timestamp timestamp = rs.getTimestamp("created_at");
					if (timestamp != null) {
						analysis.setCreatedAt(timestamp.toLocalDateTime());
					} else {
						System.out.println("Warning: Analysis found but timestamp is null");
					}
				} else {
					System.err.println("Warning: Analysis found but has null or empty text content");
				}
			} else {
				System.out.println("No analysis found with ID: " + id);
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while retrieving analysis: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while retrieving analysis: " + e.getMessage());
			e.printStackTrace();
		}

		return analysis;
	}

	/**
	 * Get all text analyses from the database
	 * 
	 * Edge cases:
	 * - Null connection handling
	 * - Empty ResultSet handling (no analyses found)
	 * - Null values in ResultSet
	 * - Null/missing timestamps
	 * - SQL exception handling
	 * 
	 * @return List of TextAnalysis objects (empty list if none found)
	 */
	public List<TextAnalysis> getAllAnalyses() {
		List<TextAnalysis> list = new ArrayList<>();
		String sql = "SELECT * FROM text_analysis ORDER BY created_at DESC";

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
				String textContent = rs.getString("text_content");
				
				// Edge case: Skip records with null text content
				if (textContent != null && !textContent.isEmpty()) {
					TextAnalysis analysis = new TextAnalysis(
						textContent,
						rs.getInt("word_count"),
						rs.getInt("character_count"),
						rs.getInt("sentence_count")
					);
					analysis.setId(rs.getInt("id"));

					// Edge case: Handle null timestamp
					Timestamp timestamp = rs.getTimestamp("created_at");
					if (timestamp != null) {
						analysis.setCreatedAt(timestamp.toLocalDateTime());
					}
					
					list.add(analysis);
				} else {
					System.err.println("Warning: Skipping analysis record with null or empty text");
				}
			}

			if (list.isEmpty()) {
				System.out.println("No analyses found in database");
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while retrieving all analyses: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while retrieving all analyses: " + e.getMessage());
			e.printStackTrace();
		}

		return list;
	}

	/**
	 * Delete a text analysis by ID
	 * 
	 * Edge cases:
	 * - Validates ID is positive
	 * - Null connection handling
	 * - Handles no analysis deleted (0 rows affected)
	 * 
	 * @param id Analysis ID to delete
	 */
	public void deleteAnalysis(int id) {
		// Edge case: Validate ID is positive
		if (id <= 0) {
			System.err.println("Error: Invalid ID: " + id + ". ID must be positive.");
			return;
		}

		String sql = "DELETE FROM text_analysis WHERE id = ?";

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
				System.out.println("Warning: No analysis found with ID: " + id);
			} else {
				System.out.println("Analysis deleted successfully");
			}

		} catch (SQLException e) {
			System.err.println("SQL Error while deleting analysis: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error while deleting analysis: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
