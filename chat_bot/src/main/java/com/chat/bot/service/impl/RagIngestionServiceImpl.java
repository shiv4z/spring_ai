package com.chat.bot.service.impl;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chat.bot.exception.DocumentProcessingException;
import com.chat.bot.service.JsonConverterService;
import com.chat.bot.service.RagIngestionService;
import com.chat.bot.utility.TextChunker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagIngestionServiceImpl implements RagIngestionService {

	private final VectorStore vectorStore;
	private final TextChunker chunker;
	private final JsonConverterService jsonConverterService;

	@Value("${app.ingestion.chunk-size:500}")
	private int chunkSize;

	@Value("${app.ingestion.chunk-overlap:50}")
	private int chunkOverlap;

	@Value("${app.ingestion.batch-size:20}")
	private int batchSize;

	@Value("${app.ingestion.enable-json-conversion:true}")
	private boolean enableJsonConversion;

	@Async("taskExecutor")
	@Override
	public void ingest(MultipartFile file) {
		String fileName = file.getOriginalFilename();

		try (InputStream inputStream = file.getInputStream();
				PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

			PDFTextStripper stripper = new PDFTextStripper();
			int totalPages = document.getNumberOfPages();

			List<Document> documents = extractDocuments(document, stripper, totalPages, fileName);

			processBatches(documents, fileName);

		} catch (Exception ex) {
			throw new DocumentProcessingException("Failed to process document: " + fileName, ex);
		}
	}

	private List<Document> extractDocuments(PDDocument document, PDFTextStripper stripper, 
			int totalPages, String fileName) throws Exception {
		List<Document> documents = new ArrayList<>();

		for (int pageNum = 1; pageNum <= totalPages; pageNum++) {
			stripper.setStartPage(pageNum);
			stripper.setEndPage(pageNum);

			String pageText = stripper.getText(document);

			if (pageText == null || pageText.isBlank()) {
				continue;
			}

			// Convert to JSON if enabled
			String processedText = pageText;
			if (enableJsonConversion) {
				try {
					log.info("Converting page {} of {} to JSON format", pageNum, fileName);
					processedText = jsonConverterService.convertToJson(pageText, fileName, pageNum);
					log.debug("JSON conversion successful for page {}", pageNum);
				} catch (Exception ex) {
					log.warn("JSON conversion failed for page {}, using original text. Error: {}", 
							pageNum, ex.getMessage());
					processedText = pageText;
				}
			}

			List<String> chunks = chunker.chunkText(processedText, chunkSize, chunkOverlap);

			for (int chunkIndex = 0; chunkIndex < chunks.size(); chunkIndex++) {
				Map<String, Object> metadata = new HashMap<>();
				metadata.put("fileName", fileName);
				metadata.put("pageNumber", pageNum);
				metadata.put("chunkIndex", chunkIndex);
				metadata.put("isJsonFormat", enableJsonConversion);

				documents.add(new Document(chunks.get(chunkIndex), metadata));
			}
		}

		return documents;
	}

	private void processBatches(List<Document> documents, String fileName) {
		for (int i = 0; i < documents.size(); i += batchSize) {
			int end = Math.min(i + batchSize, documents.size());
			List<Document> batch = documents.subList(i, end);
			int batchNumber = (i / batchSize) + 1;

			try {
				vectorStore.add(batch);
			} catch (Exception ex) {
				throw new DocumentProcessingException(
						"Failed to process batch " + batchNumber + " for file: " + fileName, ex);
			}
		}
	}
}