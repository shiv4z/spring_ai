package com.chat.bot.service;

public interface JsonConverterService {

	/**
	 * Convert extracted text to structured JSON format
	 * @param text The extracted text from PDF
	 * @param metadata Additional metadata about the document
	 * @return JSON string representation of the structured data
	 */
	String convertToJson(String text, String fileName, int pageNumber);
}
