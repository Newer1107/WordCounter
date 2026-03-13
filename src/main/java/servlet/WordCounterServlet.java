package servlet;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.TextAnalysisDAO;
import model.TextAnalysis;

/**
 * WordCounterServlet - Handles text analysis operations
 * 
 * Edge cases handled:
 * - Null parameter values
 * - Empty string handling
 * - Whitespace-only text handling
 * - Invalid ID format (non-numeric)
 * - Null servlet request/response
 * - Special characters in text
 * - Very long text handling
 * - SQL injection prevention via PreparedStatement
 */
@WebServlet("/WordCounterServlet")
public class WordCounterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private TextAnalysisDAO dao = new TextAnalysisDAO();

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
				res.sendRedirect("history.jsp");
				return;
			}

			if ("delete".equals(action)) {
				String idStr = req.getParameter("id");
				
				// Edge case: Null ID parameter
				if (idStr == null || idStr.trim().isEmpty()) {
					System.err.println("Error: ID parameter is missing");
					res.sendRedirect("history.jsp");
					return;
				}

				try {
					// Edge case: Invalid ID format (non-numeric)
					int id = Integer.parseInt(idStr.trim());
					
					// Edge case: Validate ID is positive
					if (id <= 0) {
						System.err.println("Error: Invalid ID: " + id);
						res.sendRedirect("history.jsp");
						return;
					}
					
					dao.deleteAnalysis(id);
					res.sendRedirect("history.jsp");

				} catch (NumberFormatException e) {
					System.err.println("Error: Invalid ID format: " + idStr);
					res.sendRedirect("history.jsp");
				}
			}

		} catch (Exception e) {
			System.err.println("Error in doGet: " + e.getMessage());
			e.printStackTrace();
			res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error occurred");
		}
	}

	/**
	 * Handle POST requests (text analysis)
	 * 
	 * Edge cases:
	 * - Null text parameter
	 * - Empty string handling
	 * - Whitespace-only text
	 * - Text length validation
	 * - Special characters handling
	 * - Exception handling for database operations
	 */
	protected void doPost(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		try {
			String textInput = req.getParameter("text");

			// Edge case: Null text parameter
			if (textInput == null) {
				req.setAttribute("error", "Please enter some text to analyze");
				RequestDispatcher rd = req.getRequestDispatcher("index.jsp");
				rd.forward(req, res);
				return;
			}

			// Edge case: Empty or whitespace-only text
			String trimmedText = textInput.trim();
			if (trimmedText.isEmpty()) {
				req.setAttribute("error", "Please enter some text to analyze (only spaces not allowed)");
				RequestDispatcher rd = req.getRequestDispatcher("index.jsp");
				rd.forward(req, res);
				return;
			}

			// Edge case: Very long text validation (optional limit)
			if (textInput.length() > 100000) {
				req.setAttribute("error", "Text is too long (maximum 100,000 characters)");
				RequestDispatcher rd = req.getRequestDispatcher("index.jsp");
				rd.forward(req, res);
				return;
			}

			// Calculate word count
			int wordCount = calculateWordCount(textInput);

			// Calculate character count (excluding whitespace)
			int characterCount = calculateCharacterCount(textInput);

			// Calculate sentence count
			int sentenceCount = calculateSentenceCount(textInput);

			// Edge case: Handle edge case counts (all could be 0 for certain inputs)
			if (wordCount == 0 && characterCount == 0 && sentenceCount == 0) {
				req.setAttribute("error", "Text analysis resulted in zero counts - please check your input");
				RequestDispatcher rd = req.getRequestDispatcher("index.jsp");
				rd.forward(req, res);
				return;
			}

			// Create TextAnalysis object
			TextAnalysis analysis = new TextAnalysis(textInput, wordCount, characterCount, sentenceCount);

			// Validate analysis object
			if (!analysis.isValid()) {
				req.setAttribute("error", "Invalid analysis data - please try again");
				RequestDispatcher rd = req.getRequestDispatcher("index.jsp");
				rd.forward(req, res);
				return;
			}

			// Save to database
			dao.saveAnalysis(analysis);

			// Set attributes for JSP
			req.setAttribute("textContent", textInput);
			req.setAttribute("wordCount", wordCount);
			req.setAttribute("characterCount", characterCount);
			req.setAttribute("sentenceCount", sentenceCount);

			// Forward to result page
			RequestDispatcher rd = req.getRequestDispatcher("result.jsp");
			rd.forward(req, res);

		} catch (Exception e) {
			System.err.println("Error in doPost: " + e.getMessage());
			e.printStackTrace();
			req.setAttribute("error", "An error occurred while processing your text");
			try {
				RequestDispatcher rd = req.getRequestDispatcher("index.jsp");
				rd.forward(req, res);
			} catch (Exception innerEx) {
				res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error occurred");
			}
		}
	}

	/**
	 * Calculate word count with edge case handling
	 * 
	 * Edge cases:
	 * - Null text
	 * - Empty text
	 * - Whitespace-only text
	 * - Multiple consecutive spaces
	 * - Special characters with no spaces
	 * 
	 * @param text Input text
	 * @return Number of words (0 if null or empty)
	 */
	private int calculateWordCount(String text) {
		// Edge case: Null or empty text
		if (text == null || text.trim().isEmpty()) {
			return 0;
		}

		try {
			// Split by one or more whitespace characters
			String[] words = text.trim().split("\\s+");
			
			// Edge case: Handle empty array (should not happen after trim check)
			if (words.length == 0) {
				return 0;
			}
			
			return words.length;

		} catch (Exception e) {
			System.err.println("Error calculating word count: " + e.getMessage());
			return 0;
		}
	}

	/**
	 * Calculate character count (excluding whitespace) with edge case handling
	 * 
	 * Edge cases:
	 * - Null text
	 * - Text with only whitespace
	 * - Text with special characters
	 * - Empty string after removing whitespace
	 * 
	 * @param text Input text
	 * @return Number of non-whitespace characters (0 if null)
	 */
	private int calculateCharacterCount(String text) {
		// Edge case: Null text
		if (text == null) {
			return 0;
		}

		try {
			// Remove all whitespace and count remaining characters
			String noWhitespace = text.replaceAll("\\s+", "");
			
			// Edge case: Empty string after removing whitespace
			if (noWhitespace.isEmpty()) {
				return 0;
			}
			
			return noWhitespace.length();

		} catch (Exception e) {
			System.err.println("Error calculating character count: " + e.getMessage());
			return 0;
		}
	}

	/**
	 * Calculate sentence count with edge case handling
	 * 
	 * Edge cases:
	 * - Null text
	 * - Empty text
	 * - No sentence delimiters
	 * - Multiple consecutive delimiters
	 * - Text ending without delimiter
	 * - Only whitespace after splitting
	 * 
	 * @param text Input text
	 * @return Number of sentences (0 if null or empty)
	 */
	private int calculateSentenceCount(String text) {
		// Edge case: Null or empty text
		if (text == null || text.trim().isEmpty()) {
			return 0;
		}

		try {
			// Split by sentence delimiters: . ! ?
			String[] sentences = text.split("[.!?]+");
			int count = 0;

			// Edge case: Count only non-empty sentences
			for (String sentence : sentences) {
				// Edge case: Skip whitespace-only sentences
				if (sentence != null && !sentence.trim().isEmpty()) {
					count++;
				}
			}

			// Edge case: If no delimiters found, treat as one sentence
			if (count == 0 && !text.trim().isEmpty()) {
				count = 1;
			}

			return count;

		} catch (Exception e) {
			System.err.println("Error calculating sentence count: " + e.getMessage());
			return 0;
		}
	}
}
