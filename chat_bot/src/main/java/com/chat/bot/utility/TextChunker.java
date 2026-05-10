package com.chat.bot.utility;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class TextChunker {

	public List<String> chunkText(String text, int chunkSize, int overlap) {

		List<String> chunks = new ArrayList<>();

		int start = 0;

		while (start < text.length()) {

			int end = Math.min(start + chunkSize, text.length());

			chunks.add(text.substring(start, end));

			start += (chunkSize - overlap);
		}

		return chunks;
	}
}