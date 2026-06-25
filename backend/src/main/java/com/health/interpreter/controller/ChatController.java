package com.health.interpreter.controller;

import com.health.interpreter.entity.ChatMessage;
import com.health.interpreter.service.ReportChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ReportChatService reportChatService;

    // DTO records
    public record ChatRequest(String question) {}
    public record ChatResponse(String answer) {}
    public record ChatMessageResponse(String role, String message, LocalDateTime createdAt) {}

    @PostMapping("/{reportId}")
    public ResponseEntity<ChatResponse> askQuestion(
            @PathVariable("reportId") Long reportId,
            @RequestBody ChatRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String answer = reportChatService.askQuestion(reportId, username, request.question());
        return ResponseEntity.ok(new ChatResponse(answer));
    }

    @GetMapping("/history/{reportId}")
    public ResponseEntity<List<ChatMessageResponse>> getChatHistory(@PathVariable("reportId") Long reportId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<ChatMessageResponse> history = reportChatService.getChatHistory(reportId, username).stream()
                .map(msg -> new ChatMessageResponse(msg.getRole(), msg.getMessage(), msg.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(history);
    }
}
