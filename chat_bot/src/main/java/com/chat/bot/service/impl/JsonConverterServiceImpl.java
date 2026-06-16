package com.chat.bot.service.impl;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import com.chat.bot.exception.DocumentProcessingException;
import com.chat.bot.service.JsonConverterService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JsonConverterServiceImpl implements JsonConverterService {

	private final ChatClient chatClient;

	private static final String JSON_CONVERSION_TEMPLATE = """
			Convert the following text into a structured JSON format.
			Extract key information and organize it logically.
			
			Rules:
			- Return ONLY valid JSON, no additional text
			- Include fields: fileName, pageNumber, content, extractedData
			- In extractedData, identify and extract: entities, dates, numbers, key_facts
			- Preserve important information from the original text
			
			File Name: {fileName}
			Page Number: {pageNumber}
			
			Text to convert:
			{text}
			
			Return the result as valid JSON.
			""";

	@Override
	public String convertToJson(String text, String fileName, int pageNumber) {
		try {
			log.debug("Converting text to JSON for file: {}, page: {}", fileName, pageNumber);

			// Clean up text - remove excessive whitespace and normalize
			text = cleanText(text);

			PromptTemplate promptTemplate = new PromptTemplate(JSON_CONVERSION_TEMPLATE);
			Prompt prompt = promptTemplate.create(Map.of(
					"text", text,
					"fileName", fileName,
					"pageNumber", pageNumber
			));

			String jsonResult = chatClient.prompt(prompt)
					.call()
					.content();

			// Clean up the response (remove markdown code blocks if present)
			jsonResult = cleanJsonResponse(jsonResult);

			log.debug("Successfully converted text to JSON");
			return jsonResult;

		} catch (Exception ex) {
			log.error("Failed to convert text to JSON for file: {}, page: {}", fileName, pageNumber, ex);
			throw new DocumentProcessingException(
					"Failed to convert text to JSON for file: " + fileName + ", page: " + pageNumber, ex);
		}
	}

	private String cleanText(String text) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		
		// Remove excessive whitespace and normalize
		text = text.replaceAll("\\s+", " ");
		
		// Remove control characters
		text = text.replaceAll("[\\p{Cntrl}&&[^\n\r\t]]", "");
		
		// Trim
		text = text.trim();
		
		return text;
	}

	private String cleanJsonResponse(String response) {
		if (response == null) {
			return "{}";
		}

		// Remove markdown code blocks
		response = response.trim();
		if (response.startsWith("```json")) {
			response = response.substring(7);
		} else if (response.startsWith("```")) {
			response = response.substring(3);
		}

		if (response.endsWith("```")) {
			response = response.substring(0, response.length() - 3);
		}

		return response.trim();
	}
}
