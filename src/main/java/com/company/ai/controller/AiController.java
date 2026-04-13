package com.company.ai.controller;

import com.company.ai.dto.ChatRequest;
import com.company.ai.dto.ChatResponse;
import com.company.ai.dto.SummarizeRequest;
import com.company.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for AI Assistant operations.
 *
 * <p>Base path: /api/v1/ai</p>
 *
 * <p>Endpoints:</p>
 * <ul>
 *   <li>POST /chat — Simple one-shot chat</li>
 *   <li>POST /conversation/{sessionId} — Multi-turn conversation</li>
 *   <li>DELETE /conversation/{sessionId} — Clear conversation</li>
 *   <li>POST /summarize — Summarize text</li>
 *   <li>GET /health — AI model health check</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Assistant", description = "AI-powered chat, conversation, and summarization APIs")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    // ==========================================
    // 1. Simple Chat
    // ==========================================

    @PostMapping("/chat")
    @Operation(summary = "Simple Chat", description = "Send a single message and get an AI response. No conversation memory.")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("POST /api/v1/ai/chat — message length: {}", request.message().length());
        ChatResponse response = aiService.chat(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/chat")
    @Operation(summary = "Quick Chat (GET)", description = "Quick chat via query parameter. For testing purposes.")
    public ResponseEntity<ChatResponse> chatGet(
            @RequestParam(value = "message", defaultValue = "Hello, how can you help me?") String message) {
        ChatRequest request = new ChatRequest(message, null, null);
        ChatResponse response = aiService.chat(request);
        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 2. Multi-Turn Conversation
    // ==========================================

    @PostMapping("/conversation/{sessionId}")
    @Operation(summary = "Conversation", description = "Multi-turn conversation with memory. Use a unique sessionId per user/session.")
    public ResponseEntity<ChatResponse> converse(
            @PathVariable String sessionId,
            @Valid @RequestBody ChatRequest request) {
        log.info("POST /api/v1/ai/conversation/{} — message length: {}", sessionId, request.message().length());
        ChatResponse response = aiService.converse(sessionId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/conversation/{sessionId}")
    @Operation(summary = "Clear Conversation", description = "Clear the conversation history for a given sessionId.")
    public ResponseEntity<Map<String, String>> clearConversation(@PathVariable String sessionId) {
        aiService.clearConversation(sessionId);
        return ResponseEntity.ok(Map.of("status", "cleared", "sessionId", sessionId));
    }

    // ==========================================
    // 3. Summarization
    // ==========================================

    @PostMapping("/summarize")
    @Operation(summary = "Summarize Text", description = "Summarize a long text into concise output.")
    public ResponseEntity<ChatResponse> summarize(@Valid @RequestBody SummarizeRequest request) {
        log.info("POST /api/v1/ai/summarize — text length: {}", request.text().length());
        ChatResponse response = aiService.summarize(request);
        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 4. Health Check
    // ==========================================

    @GetMapping("/health")
    @Operation(summary = "AI Health Check", description = "Check if the AI model is reachable and responding.")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        boolean available = aiService.isModelAvailable();
        Map<String, Object> health = Map.of(
                "status", available ? "UP" : "DOWN",
                "model", "ollama/llama3",
                "service", "ai-assistant"
        );
        return available ? ResponseEntity.ok(health) : ResponseEntity.status(503).body(health);
    }
}
