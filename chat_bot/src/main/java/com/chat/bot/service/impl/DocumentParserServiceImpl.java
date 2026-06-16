package com.chat.bot.service.impl;

import java.io.InputStream;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chat.bot.exception.DocumentProcessingException;
import com.chat.bot.service.DocumentParserService;

@Service
public class DocumentParserServiceImpl implements DocumentParserService {

	@Override
	public String extractText(MultipartFile file) {
		try (InputStream inputStream = file.getInputStream();
				PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

			PDFTextStripper stripper = new PDFTextStripper();
			return stripper.getText(document);

		} catch (Exception ex) {
			throw new DocumentProcessingException(
					"Failed to extract text from file: " + file.getOriginalFilename(), ex);
		}
	}
}