package com.chat.bot.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chat.bot.dto.UploadResponse;
import com.chat.bot.service.RagIngestionService;
import com.chat.bot.validator.FileValidator;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/document")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "APIs for document upload and ingestion")
public class UploadRestController {

	private final RagIngestionService ingestionService;
	private final FileValidator fileValidator;

	@PostMapping(value = "/upload")
	@Operation(summary = "Upload PDF document", description = "Upload a PDF document for RAG ingestion")
	@ApiResponse(responseCode = "202", description = "Document accepted for processing")
	@ApiResponse(responseCode = "400", description = "Invalid file")
	public ResponseEntity<UploadResponse> uploadDocument(@RequestParam("file") MultipartFile file) {
		log.info("Received upload request for file: {}", file.getOriginalFilename());

		fileValidator.validateFile(file);

		ingestionService.ingest(file);

		UploadResponse response = new UploadResponse(
				"Document accepted for processing",
				file.getOriginalFilename(),
				file.getSize(),
				"PROCESSING"
		);

		log.info("File {} accepted for processing", file.getOriginalFilename());
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
	}
}