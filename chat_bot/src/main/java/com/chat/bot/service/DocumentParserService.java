package com.chat.bot.service;

import org.springframework.web.multipart.MultipartFile;

public interface DocumentParserService {

	String extractText(MultipartFile file);

}
