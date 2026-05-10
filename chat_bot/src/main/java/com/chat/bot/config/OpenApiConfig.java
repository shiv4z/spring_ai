package com.chat.bot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("RAG Chat Bot API")
                        .version("1.0.0")
                        .description("AI-powered chat bot with RAG capabilities")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@example.com")));
    }
}
