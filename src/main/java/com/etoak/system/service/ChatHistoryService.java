package com.etoak.system.service;

import com.etoak.system.entity.ChatMessage;
import com.etoak.system.entity.ChatSession;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

public interface ChatHistoryService {
    ChatSession createSession(Integer userId, String firstMsg);
    List<ChatSession> getUserSessions(Integer userId);
    List<ChatMessage> getSessionMessages(Long sessionId);
    List<Message> getRecentAiMessages(Long sessionId, int limit);
    void saveMessage(Long sessionId, String role, String content);
    void deleteSession(Long sessionId);
}
