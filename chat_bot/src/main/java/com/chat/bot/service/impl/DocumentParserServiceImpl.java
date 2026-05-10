package com.chat.bot.service.impl;

import java.io.InputStream;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chat.bot.exception.DocumentProcessingException;
import com.chat.bot.service.DocumentParserService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DocumentParserServiceImpl implements DocumentParserService {

	@Override
	public String extractText(MultipartFile file) {
		log.info("Extracting text from file: {}", file.getOriginalFilename());

		try (InputStream inputStream = file.getInputStream();
				PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

			PDFTextStripper stripper = new PDFTextStripper();
			String text = stripper.getText(document);

			log.info("Successfully extracted {} characters from file: {}", 
					text.length(), file.getOriginalFilename());

			return text;
		} catch (Exception ex) {
			log.error("Failed to extract text from file: {}", file.getOriginalFilename(), ex);
			throw new DocumentProcessingException(
					"Failed to extract text from file: " + file.getOriginalFilename(), ex);
		}
	}
}