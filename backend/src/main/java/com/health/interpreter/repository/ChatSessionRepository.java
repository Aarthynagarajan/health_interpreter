package com.health.interpreter.repository;

import com.health.interpreter.entity.ChatSession;
import com.health.interpreter.entity.Report;
import com.health.interpreter.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    Optional<ChatSession> findByUserAndReport(User user, Report report);
}
