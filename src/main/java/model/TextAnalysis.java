package model;

import java.time.LocalDateTime;

/**
 * TextAnalysis Model Class
 * 
 * Edge cases handled:
 * - Null textContent validation
 * - Empty text validation
 * - Negative count validation (word, character, sentence)
 * - ID validation (0 or negative values)
 * - CreatedAt null check
 * - TextPreview null safety
 */
public class TextAnalysis {
	private int id;
	private String textContent;
	private int wordCount;
	private int characterCount;
	private int sentenceCount;
	private LocalDateTime createdAt;

	/**
	 * Constructor with validation
	 * @param textContent Text to analyze (must not be null or empty)
	 * @param wordCount Number of words
	 * @param characterCount Number of characters
	 * @param sentenceCount Number of sentences
	 */
	public TextAnalysis(String textContent, int wordCount, int characterCount, int sentenceCount) {
		// Validate text content
		if (textContent != null && !textContent.trim().isEmpty()) {
			this.textContent = textContent;
		} else {
			this.textContent = null;
			System.err.println("Warning: TextAnalysis created with null or empty text content");
		}
		
		// Validate counts (should be non-negative)
		this.wordCount = Math.max(0, wordCount);
		this.characterCount = Math.max(0, characterCount);
		this.sentenceCount = Math.max(0, sentenceCount);
	}

	/**
	 * Validate if TextAnalysis object has valid data
	 * @return true if textContent is not null, not empty, and counts are non-negative
	 */
	public boolean isValid() {
		return textContent != null && !textContent.isEmpty() && 
		       wordCount >= 0 && characterCount >= 0 && sentenceCount >= 0;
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

	public String getTextContent() {
		return textContent;
	}

	public void setTextContent(String textContent) {
		// Edge case: Validate text is not null or empty
		if (textContent != null && !textContent.trim().isEmpty()) {
			this.textContent = textContent;
		} else {
			System.err.println("Invalid text content: cannot be null or empty");
		}
	}

	public int getWordCount() {
		return wordCount;
	}

	public void setWordCount(int wordCount) {
		// Edge case: Validate count is non-negative
		if (wordCount >= 0) {
			this.wordCount = wordCount;
		} else {
			System.err.println("Invalid word count: " + wordCount + ". Must be non-negative.");
		}
	}

	public int getCharacterCount() {
		return characterCount;
	}

	public void setCharacterCount(int characterCount) {
		// Edge case: Validate count is non-negative
		if (characterCount >= 0) {
			this.characterCount = characterCount;
		} else {
			System.err.println("Invalid character count: " + characterCount + ". Must be non-negative.");
		}
	}

	public int getSentenceCount() {
		return sentenceCount;
	}

	public void setSentenceCount(int sentenceCount) {
		// Edge case: Validate count is non-negative
		if (sentenceCount >= 0) {
			this.sentenceCount = sentenceCount;
		} else {
			System.err.println("Invalid sentence count: " + sentenceCount + ". Must be non-negative.");
		}
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		// Edge case: createdAt can be null (not set yet)
		this.createdAt = createdAt;
	}

	/**
	 * Get preview of text content with null safety
	 * Edge case: Handles null textContent and short content
	 */
	public String getTextPreview() {
		// Edge case: Handle null text content
		if (textContent == null) {
			return "No content";
		}
		
		// Edge case: Handle empty text
		if (textContent.isEmpty()) {
			return "Empty content";
		}
		
		// Edge case: Handle very short text
		if (textContent.length() <= 50) {
			return textContent;
		}
		
		return textContent.substring(0, 50) + "...";
	}

	@Override
	public String toString() {
		return "TextAnalysis{" +
				"id=" + id +
				", textContent='" + getTextPreview() + '\'' +
				", wordCount=" + wordCount +
				", characterCount=" + characterCount +
				", sentenceCount=" + sentenceCount +
				", createdAt=" + createdAt +
				'}';
	}
}
