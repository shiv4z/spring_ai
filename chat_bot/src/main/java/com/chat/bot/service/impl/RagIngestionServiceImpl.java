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

	@Value("${app.ingestion.chunk-size:500}")
	private int chunkSize;

	@Value("${app.ingestion.chunk-overlap:50}")
	private int chunkOverlap;

	@Value("${app.ingestion.batch-size:20}")
	private int batchSize;

	@Async("taskExecutor")
	@Override
	public void ingest(MultipartFile file) {
		long startTime = System.currentTimeMillis();
		String fileName = file.getOriginalFilename();

		log.info("Starting ingestion for file: {}", fileName);

		try (InputStream inputStream = file.getInputStream();
				PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {

			PDFTextStripper stripper = new PDFTextStripper();
			int totalPages = document.getNumberOfPages();

			log.info("Processing {} pages from file: {}", totalPages, fileName);

			List<Document> documents = extractDocuments(document, stripper, totalPages, fileName);

			log.info("Extracted {} chunks from {} pages", documents.size(), totalPages);

			processBatches(documents, fileName);

			long totalTime = (System.currentTimeMillis() - startTime) / 1000;
			log.info("Ingestion completed for file: {} in {} seconds", fileName, totalTime);

		} catch (Exception ex) {
			log.error("Failed to ingest file: {}", fileName, ex);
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
				log.debug("Skipping empty page {} in file: {}", pageNum, fileName);
				continue;
			}

			List<String> chunks = chunker.chunkText(pageText, chunkSize, chunkOverlap);

			for (int chunkIndex = 0; chunkIndex < chunks.size(); chunkIndex++) {
				Map<String, Object> metadata = new HashMap<>();
				metadata.put("fileName", fileName);
				metadata.put("pageNumber", pageNum);
				metadata.put("chunkIndex", chunkIndex);

				documents.add(new Document(chunks.get(chunkIndex), metadata));
			}

			if (pageNum % 10 == 0) {
				log.debug("Processed {} of {} pages", pageNum, totalPages);
			}
		}

		return documents;
	}

	private void processBatches(List<Document> documents, String fileName) {
		int totalBatches = (int) Math.ceil((double) documents.size() / batchSize);

		for (int i = 0; i < documents.size(); i += batchSize) {
			int end = Math.min(i + batchSize, documents.size());
			List<Document> batch = documents.subList(i, end);
			int batchNumber = (i / batchSize) + 1;

			long batchStart = System.currentTimeMillis();

			try {
				vectorStore.add(batch);
				long batchTime = (System.currentTimeMillis() - batchStart) / 1000;
				log.info("Batch {}/{} completed for file: {} in {} seconds", 
						batchNumber, totalBatches, fileName, batchTime);
			} catch (Exception ex) {
				log.error("Failed to process batch {}/{} for file: {}", 
						batchNumber, totalBatches, fileName, ex);
				throw new DocumentProcessingException(
						"Failed to process batch " + batchNumber + " for file: " + fileName, ex);
			}
		}
	}
}