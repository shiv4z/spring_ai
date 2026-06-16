package com.chat.bot.service;

import java.util.Map;

public interface DatabaseQueryService {
    
    Map<String, Object> executeQuery(String naturalLanguageQuery);
    
    String generateSqlFromNaturalLanguage(String query);
}
