package com.ai.copilot.controller;

import com.ai.copilot.entity.ChatSession;
import com.ai.copilot.entity.Message;
import com.ai.copilot.repository.ChatSessionRepository;
import com.ai.copilot.repository.MessageRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;

import java.time.Instant;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "alice")
public class ChatControllerWebTest {

    private final MockMvc mockMvc;
    private final ChatSessionRepository chatSessionRepository;
    private final MessageRepository messageRepository;

    private ChatSession session;

    @Autowired
    public ChatControllerWebTest(MockMvc mockMvc, ChatSessionRepository chatSessionRepository, MessageRepository messageRepository) {
        this.mockMvc = mockMvc;
        this.chatSessionRepository = chatSessionRepository;
        this.messageRepository = messageRepository;
    }

    @BeforeEach
    void setup() {
        messageRepository.deleteAll();
        chatSessionRepository.deleteAll();

        session = new ChatSession();
        session.setSessionId("test-session-123");
        session.setTitle("Test Session");
        session.setOwnerUsername("alice");
        session.setCreatedAt(Instant.now());
        chatSessionRepository.save(session);

        Message msg = new Message();
        msg.setSessionId(session.getSessionId());
        msg.setRole("USER");
        msg.setContent("Hello");
        msg.setTimestamp(Instant.now());
        messageRepository.save(msg);
    }

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        chatSessionRepository.deleteAll();
    }

    @Test
    void unauthenticatedApiRequestReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/copilot/sessions").with(anonymous()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCannotReadAnotherUsersSession() throws Exception {
        ChatSession other = new ChatSession();
        other.setSessionId("private-to-bob");
        other.setTitle("Bob private chat");
        other.setOwnerUsername("bob");
        other.setCreatedAt(Instant.now());
        chatSessionRepository.save(other);
        mockMvc.perform(get("/api/copilot/history/" + other.getSessionId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotDeleteAnotherUsersSession() throws Exception {
        ChatSession other = new ChatSession();
        other.setSessionId("private-to-bob-delete");
        other.setTitle("Bob private chat");
        other.setOwnerUsername("bob");
        other.setCreatedAt(Instant.now());
        chatSessionRepository.save(other);
        mockMvc.perform(delete("/api/copilot/delete/" + other.getSessionId()).with(csrf()))
                .andExpect(status().isNotFound());
        org.junit.jupiter.api.Assertions.assertTrue(
                chatSessionRepository.findBySessionIdAndOwnerUsername(other.getSessionId(), "bob").isPresent());
    }

    @Test
    void userCannotRenameAnotherUsersSession() throws Exception {
        ChatSession other = new ChatSession();
        other.setSessionId("private-to-bob-rename");
        other.setTitle("Bob private chat");
        other.setOwnerUsername("bob");
        other.setCreatedAt(Instant.now());
        chatSessionRepository.save(other);
        mockMvc.perform(post("/api/copilot/rename/" + other.getSessionId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Changed by Alice\"}"))
                .andExpect(status().isNotFound());
        org.junit.jupiter.api.Assertions.assertEquals("Bob private chat",
                chatSessionRepository.findBySessionIdAndOwnerUsername(other.getSessionId(), "bob").orElseThrow().getTitle());
    }

    @Test
    void userCannotSendMessageToAnotherUsersSession() throws Exception {
        ChatSession other = new ChatSession();
        other.setSessionId("private-to-bob-chat");
        other.setTitle("Bob private chat");
        other.setOwnerUsername("bob");
        other.setCreatedAt(Instant.now());
        chatSessionRepository.save(other);
        mockMvc.perform(post("/api/copilot/chat").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":\"private-to-bob-chat\",\"message\":\"Hello\"}"))
                .andExpect(status().isNotFound());
        org.junit.jupiter.api.Assertions.assertTrue(
                messageRepository.findBySessionIdOrderByTimestampAsc(other.getSessionId()).isEmpty());
    }

    @Test
    void historyWithSessionIdReturnsMessages() throws Exception {
        mockMvc.perform(get("/api/copilot/history/" + session.getSessionId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("Hello")));
    }

    @Test
    void historyWithoutSessionIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/copilot/history")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Missing sessionId")));
    }

    @Test
    void deleteWithoutSessionIdReturnsBadRequest() throws Exception {
        mockMvc.perform(delete("/api/copilot/delete").with(csrf())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Missing sessionId")));
    }

    @Test
    void deleteWithSessionIdDeletes() throws Exception {
        // ensure session exists
        String sid = session.getSessionId();
        mockMvc.perform(delete("/api/copilot/delete/" + sid).with(csrf())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("success")));

        // Verify session removed
        org.junit.jupiter.api.Assertions.assertFalse(chatSessionRepository.findBySessionId(sid).isPresent());
        // Verify messages removed
        org.junit.jupiter.api.Assertions.assertTrue(messageRepository.findBySessionIdOrderByTimestampAsc(sid).isEmpty());
    }
    @Test
    void chatRejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/api/copilot/chat").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":\"test-session-123\",\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void renameRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/copilot/rename/" + session.getSessionId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }
}
