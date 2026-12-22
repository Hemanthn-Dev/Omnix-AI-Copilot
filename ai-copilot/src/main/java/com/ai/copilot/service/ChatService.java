package com.ai.copilot.service;

import com.ai.copilot.entity.ChatSession;
import com.ai.copilot.entity.Message;
import com.ai.copilot.repository.ChatSessionRepository;
import com.ai.copilot.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final ChatSessionRepository chatSessionRepository;
    private final MessageRepository messageRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ai.api.key:}")
    private String apiKey;
    @Value("${ai.api.url}")
    private String apiUrl;

    public ChatService(ChatSessionRepository chatSessionRepository, MessageRepository messageRepository) {
        this.chatSessionRepository = chatSessionRepository;
        this.messageRepository = messageRepository;
    }

    public String startNewSession(String ownerUsername) {
        String sessionId = UUID.randomUUID().toString();
        ChatSession session = new ChatSession();
        session.setSessionId(sessionId);
        session.setOwnerUsername(ownerUsername);
        session.setCreatedAt(Instant.now());
        session.setTitle("New Chat");
        chatSessionRepository.save(session);
        log.info("Created a chat session for account {}", ownerUsername);
        return sessionId;
    }

    public List<ChatSession> listSessions(String ownerUsername) {
        return chatSessionRepository.findAllByOwnerUsername(ownerUsername).stream()
                .sorted(Comparator.comparing(ChatSession::getCreatedAt).reversed()).toList();
    }

    public List<Message> getHistory(String sessionId, String ownerUsername) {
        requireOwnedSession(sessionId, ownerUsername);
        return messageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
    }

    public String sendMessage(String sessionId, String userContent, String ownerUsername) {
        requireOwnedSession(sessionId, ownerUsername);
        Message userMsg = new Message(sessionId, "USER", userContent);
        userMsg.setTimestamp(Instant.now());
        messageRepository.save(userMsg);

        String aiResponse = callGemini(userContent);
        Message aiMsg = new Message(sessionId, "AI", aiResponse);
        aiMsg.setTimestamp(Instant.now());
        messageRepository.save(aiMsg);
        return aiResponse;
    }

    private ChatSession requireOwnedSession(String sessionId, String ownerUsername) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID is required");
        }
        return chatSessionRepository.findBySessionIdAndOwnerUsername(sessionId, ownerUsername)
                .orElseThrow(() -> new NoSuchElementException("Session not found"));
    }

    private String callGemini(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            log.error("Gemini API key is not configured");
            throw new IllegalStateException("AI service is not configured");
        }
        Map<String, Object> requestBody = Map.of("contents",
                List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", apiKey);
        try {
            Map<String, Object> response = restTemplate.postForObject(
                    apiUrl, new HttpEntity<>(requestBody, headers), Map.class);
            if (response == null || !(response.get("candidates") instanceof List<?> candidates)
                    || candidates.isEmpty()) {
                throw new IllegalStateException("AI service returned no candidates");
            }
            Object contentObject = ((Map<?, ?>) candidates.get(0)).get("content");
            if (!(contentObject instanceof Map<?, ?> content)
                    || !(content.get("parts") instanceof List<?> parts) || parts.isEmpty()
                    || !(((Map<?, ?>) parts.get(0)).get("text") instanceof String reply)) {
                throw new IllegalStateException("AI service returned an invalid response");
            }
            return reply;
        } catch (Exception e) {
            log.error("Gemini API request failed");
            throw new IllegalStateException("AI service request failed", e);
        }
    }

    @Transactional
    public boolean deleteSession(String sessionId, String ownerUsername) {
        Optional<ChatSession> session = chatSessionRepository.findBySessionIdAndOwnerUsername(sessionId, ownerUsername);
        if (session.isEmpty()) return false;
        messageRepository.deleteAllBySessionId(sessionId);
        chatSessionRepository.delete(session.get());
        return true;
    }

    @Transactional
    public void renameSession(String sessionId, String newTitle, String ownerUsername) {
        ChatSession session = requireOwnedSession(sessionId, ownerUsername);
        session.setTitle(newTitle);
        chatSessionRepository.save(session);
    }
}