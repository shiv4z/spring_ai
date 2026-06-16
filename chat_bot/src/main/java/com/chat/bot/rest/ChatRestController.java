package com.chat.bot.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.bot.dto.ChatRequest;
import com.chat.bot.service.HybridChatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Validated
@Tag(name = "Chat", description = "Hybrid RAG + Database chat APIs")
public class ChatRestController {

	private final ChatClient chatClient;
	private final VectorStore vectorStore;
	private final HybridChatService hybridChatService;

	@PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	@Operation(summary = "Chat with AI (Streaming)", description = "Send a question and receive streaming response based on uploaded documents")
	@ApiResponse(responseCode = "200", description = "Streaming response")
	public Flux<ServerSentEvent<String>> chat(@Valid @RequestBody ChatRequest request) {
		SearchRequest searchRequest = SearchRequest.defaults().withTopK(3);
		
		QuestionAnswerAdvisor advisor = new QuestionAnswerAdvisor(vectorStore, searchRequest);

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
				.map(token -> ServerSentEvent.builder(token).build());
	}

	@PostMapping("/query")
	@Operation(summary = "Hybrid Chat Query", description = "Intelligently routes to database or RAG based on query type")
	@ApiResponse(responseCode = "200", description = "Query response")
	public ResponseEntity<String> hybridQuery(@Valid @RequestBody ChatRequest request) {
		String response = hybridChatService.processQuery(request.getQuestion());
		return ResponseEntity.ok(response);
	}
}