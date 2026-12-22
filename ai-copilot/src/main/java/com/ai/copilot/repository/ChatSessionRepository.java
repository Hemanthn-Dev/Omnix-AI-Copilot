package com.ai.copilot.repository;

import com.ai.copilot.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    Optional<ChatSession> findBySessionId(String sessionId);

    boolean existsBySessionId(String sessionId);

    java.util.List<ChatSession> findAllByOwnerUsername(String ownerUsername);

    Optional<ChatSession> findBySessionIdAndOwnerUsername(String sessionId, String ownerUsername);

    void deleteBySessionIdAndOwnerUsername(String sessionId, String ownerUsername);
}
