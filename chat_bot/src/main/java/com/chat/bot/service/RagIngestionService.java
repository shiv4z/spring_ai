package com.chat.bot.service;

import org.springframework.web.multipart.MultipartFile;

public interface RagIngestionService {

	void ingest(MultipartFile file);

}
