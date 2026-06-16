package com.chat.bot.utility;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class TextChunker {

	public List<String> chunkText(String text, int chunkSize, int overlap) {

		List<String> chunks = new ArrayList<>();

		// Clean and normalize text first - remove extra whitespace
		text = text.replaceAll("\\s+", " ").trim();

		if (text.isEmpty()) {
			return chunks;
		}

		int start = 0;

		while (start < text.length()) {

			int end = Math.min(start + chunkSize, text.length());

			// Adjust end to avoid breaking words
			if (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
				// Look for the next space after current position
				int nextSpace = text.indexOf(' ', end);
				// Look for the previous space before current position
				int prevSpace = text.lastIndexOf(' ', end);
				
				// If there's a space nearby (within 50 chars), use it
				if (prevSpace > start && (end - prevSpace) < 50) {
					end = prevSpace;
				} else if (nextSpace != -1 && (nextSpace - end) < 50) {
					end = nextSpace;
				}
			}

			String chunk = text.substring(start, end).trim();
			
			if (!chunk.isEmpty()) {
				chunks.add(chunk);
			}

			// Move start forward, accounting for overlap
			int step = chunkSize - overlap;
			if (step <= 0) {
				step = chunkSize; // Prevent infinite loop
			}
			
			start += step;
		}

		return chunks;
	}
}
