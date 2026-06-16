package com.chat.bot.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.chat.bot.service.DatabaseQueryService;
import com.chat.bot.service.HybridChatService;
import com.chat.bot.service.RagChatService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HybridChatServiceImpl implements HybridChatService {

    private final DatabaseQueryService databaseQueryService;
    private final RagChatService ragChatService;

    private static final List<String> DATABASE_KEYWORDS = Arrays.asList(
        "how many", "count", "total", "number of", "list", "show",
        "plan", "project", "created", "active", "financial year",
        "state", "local body", "status"
    );

    @Override
    public String processQuery(String question) {
        if (isDatabaseQuery(question)) {
            Map<String, Object> result = databaseQueryService.executeQuery(question);
            return formatDatabaseResponse(result);
        } else {
            return ragChatService.ask(question);
        }
    }

    @Override
    public boolean isDatabaseQuery(String question) {
        String queryLower = question.toLowerCase();
        
        long matchCount = DATABASE_KEYWORDS.stream()
                .filter(queryLower::contains)
                .count();

        return matchCount >= 2;
    }

    private String formatDatabaseResponse(Map<String, Object> result) {
        if (result.containsKey("error")) {
            return "I encountered an error while querying the database: " + result.get("error");
        }

        return result.getOrDefault("message", "Query executed successfully.").toString();
    }
}
