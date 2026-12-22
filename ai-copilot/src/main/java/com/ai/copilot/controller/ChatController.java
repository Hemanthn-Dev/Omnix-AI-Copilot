package com.ai.copilot.controller;

import com.ai.copilot.dto.SessionSummary;
import com.ai.copilot.entity.ChatSession;
import com.ai.copilot.entity.Message;
import com.ai.copilot.service.ChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api/copilot")
@Validated
public class ChatController {
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private final ChatService chatService;

    public ChatController(ChatService chatService) { this.chatService = chatService; }

    @PostMapping(value="/new", produces=MediaType.APPLICATION_JSON_VALUE)
    public Map<String,String> startNew(Principal principal) {
        return Map.of("sessionId", chatService.startNewSession(principal.getName()));
    }

    @GetMapping(value="/sessions", produces=MediaType.APPLICATION_JSON_VALUE)
    public List<SessionSummary> sessions(Principal principal) {
        return chatService.listSessions(principal.getName()).stream()
                .map(s -> new SessionSummary(s.getSessionId(), s.getTitle(), s.getCreatedAt().toString()))
                .toList();
    }

    @GetMapping(value="/history/{sessionId}", produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> history(@PathVariable @NotBlank @Size(max=64) String sessionId, Principal principal) {
        try {
            List<Message> messages = chatService.getHistory(sessionId, principal.getName());
            return ResponseEntity.ok(messages);
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Session not found."));
        }
    }

    @GetMapping(value="/history", produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,String>> historyMissing() {
        return ResponseEntity.badRequest().body(Map.of("error", "Missing sessionId in path"));
    }

    public static class ChatRequest {
        @NotBlank @Size(max=64) public String sessionId;
        @NotBlank @Size(max=8000) public String message;
        public String getSessionId(){return sessionId;}
        public void setSessionId(String value){sessionId=value;}
        public String getMessage(){return message;}
        public void setMessage(String value){message=value;}
    }

    @PostMapping(value="/chat", consumes=MediaType.APPLICATION_JSON_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,String>> chat(@Valid @RequestBody ChatRequest request, Principal principal) {
        try {
            return ResponseEntity.ok(Map.of("reply", chatService.sendMessage(
                    request.sessionId, request.message, principal.getName())));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("reply", "Session not found."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("reply", "Invalid request."));
        } catch (IllegalStateException ex) {
            log.warn("AI service unavailable for account {}", principal.getName());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("reply", "The AI service is temporarily unavailable. Please try again later."));
        }
    }

    @DeleteMapping("/delete/{sessionId}")
    public ResponseEntity<Map<String,String>> deleteChat(
            @PathVariable @NotBlank @Size(max=64) String sessionId, Principal principal) {
        boolean deleted = chatService.deleteSession(sessionId, principal.getName());
        if (!deleted) return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status","failed","message","Chat not found"));
        return ResponseEntity.ok(Map.of("status","success","message","Chat deleted successfully"));
    }

    @DeleteMapping(value="/delete", produces=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,String>> deleteMissing() {
        return ResponseEntity.badRequest().body(Map.of("status","failed","message","Missing sessionId"));
    }

    public record RenameRequest(@NotBlank @Size(max=80) String title) {}

    @PostMapping("/rename/{sessionId}")
    public ResponseEntity<?> renameChatSession(
            @PathVariable @NotBlank @Size(max=64) String sessionId,
            @Valid @RequestBody RenameRequest body, Principal principal) {
        try {
            chatService.renameSession(sessionId, body.title().trim(), principal.getName());
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Session not found."));
        }
    }
}