package com.shiv.in.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chat")
public class ChatRestController {

	private ChatClient chatClient;

	public ChatRestController(ChatClient.Builder builder) {
		this.chatClient = builder.build();
	}

	@GetMapping
	public String chat(@RequestParam String query) {
		return chatClient.prompt(query).call().content();
	}

	@GetMapping(value = "/ai", produces = MediaType.TEXT_PLAIN_VALUE)
	public Flux<String> generation(@RequestParam String userInput) {
		return chatClient.prompt().user(userInput).stream().content();
	}

}
