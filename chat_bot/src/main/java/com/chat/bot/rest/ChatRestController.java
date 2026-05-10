package com.chat.bot.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.bot.dto.ChatRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Validated
@Tag(name = "Chat", description = "RAG-based chat APIs")
public class ChatRestController {

	private final ChatClient chatClient;
	private final VectorStore vectorStore;

	@PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	@Operation(summary = "Chat with AI", description = "Send a question and receive streaming response based on uploaded documents")
	@ApiResponse(responseCode = "200", description = "Streaming response")
	public Flux<ServerSentEvent<String>> chat(@Valid @RequestBody ChatRequest request) {
		log.info("Received chat request with question length: {}", request.getQuestion().length());

		QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(vectorStore)
				.searchRequest(SearchRequest.builder().topK(3).build()).build();

		return chatClient.prompt()
				.advisors(advisor)
				.system("""
						You are an AI assistant.
						Answer clearly and concisely.
						Use context from uploaded documents.
						If the context doesn't contain relevant information, politely state that.
						""")
				.user(request.getQuestion())
				.stream()
				.content()
				.doOnError(error -> log.error("Error during chat streaming: {}", error.getMessage(), error))
				.map(token -> ServerSentEvent.builder(token).build());
	}
}