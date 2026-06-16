package com.chat.bot.service;

public interface HybridChatService {
    
    String processQuery(String question);
    
    boolean isDatabaseQuery(String question);
}
