package com.chat.bot.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.chat.bot.service.RagChatService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RagChatServiceImpl implements RagChatService {

	private final VectorStore vectorStore;
	private final ChatClient.Builder builder;

	@Value("${app.chat.top-k:5}")
	private int topK;

	@Override
	public String ask(String question) {
		SearchRequest searchRequest = SearchRequest.defaults().withTopK(topK);

		List<Document> documents = vectorStore.similaritySearch(searchRequest);

		String context = documents.stream()
				.map(Document::getContent)
				.collect(Collectors.joining("\n\n"));

		String prompt = """
				Answer based only on the context below.
				If the context doesn't contain relevant information, say so.

				Context:
				%s

				Question:
				%s
				""".formatted(context, question);

		ChatClient chatClient = builder.build();

		return chatClient.prompt().user(prompt).call().content();
	}
}