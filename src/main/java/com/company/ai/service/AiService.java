package com.company.ai.service;

import com.company.ai.config.AiProperties;
import com.company.ai.dto.ChatRequest;
import com.company.ai.dto.ChatResponse;
import com.company.ai.dto.SummarizeRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core AI service handling all AI interactions.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Simple chat (stateless)</li>
 *   <li>Conversation with memory (stateful per session)</li>
 *   <li>Text summarization</li>
 * </ul>
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private final ChatClient chatClient;
    private final OllamaChatModel ollamaChatModel;
    private final AiProperties aiProperties;

    @Value("${spring.ai.ollama.chat.model:llama3}")
    private String modelName;

    /**
     * In-memory conversation store. In production, replace with Redis/DB.
     * Key = sessionId, Value = list of messages (alternating user/assistant).
     */
    private final Map<String, List<String>> conversationMemory = new ConcurrentHashMap<>();

    public AiService(OllamaChatModel ollamaChatModel, ChatClient.Builder chatClientBuilder, AiProperties aiProperties) {
        this.ollamaChatModel = ollamaChatModel;
        this.chatClient = chatClientBuilder.build();
        this.aiProperties = aiProperties;
    }

    // ==========================================
    // 1. Simple Chat (Stateless)
    // ==========================================

    /**
     * Simple one-shot chat — no memory, no context.
     */
    public ChatResponse chat(ChatRequest request) {
        log.info("Processing chat request: message length={}", request.message().length());
        long start = System.currentTimeMillis();

        String systemPrompt = request.systemPrompt() != null
                ? request.systemPrompt()
                : aiProperties.getDefaultSystemPrompt();

        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(request.message())
                .call()
                .content();

        long elapsed = System.currentTimeMillis() - start;
        log.info("Chat response generated in {} ms", elapsed);

        return ChatResponse.of(
                response != null ? response : "No response generated",
                modelName,
                request.message(),
                elapsed
        );
    }

    // ==========================================
    // 2. Conversation with Memory (Stateful)
    // ==========================================

    /**
     * Multi-turn conversation with session-based memory.
     * Each sessionId maintains its own conversation history.
     */
    public ChatResponse converse(String sessionId, ChatRequest request) {
        log.info("Processing conversation: sessionId={}, message length={}", sessionId, request.message().length());
        long start = System.currentTimeMillis();

        // Get or create conversation history
        List<String> history = conversationMemory.computeIfAbsent(sessionId, k -> new ArrayList<>());

        // Build context from history
        StringBuilder contextBuilder = new StringBuilder();
        contextBuilder.append(aiProperties.getDefaultSystemPrompt()).append("\n\n");
        contextBuilder.append("Previous conversation:\n");
        for (String msg : history) {
            contextBuilder.append(msg).append("\n");
        }

        // Call AI with full context
        String response = chatClient.prompt()
                .system(contextBuilder.toString())
                .user(request.message())
                .call()
                .content();

        // Store in memory (limit size)
        history.add("User: " + request.message());
        history.add("Assistant: " + response);
        if (history.size() > aiProperties.getMaxConversationHistory() * 2) {
            history.subList(0, 2).clear(); // Remove oldest pair
        }

        long elapsed = System.currentTimeMillis() - start;
        log.info("Conversation response generated in {} ms, history size={}", elapsed, history.size());

        return ChatResponse.of(
                response != null ? response : "No response generated",
                modelName,
                request.message(),
                elapsed
        );
    }

    /**
     * Clear conversation history for a session.
     */
    public void clearConversation(String sessionId) {
        conversationMemory.remove(sessionId);
        log.info("Cleared conversation history for sessionId={}", sessionId);
    }

    // ==========================================
    // 3. Text Summarization
    // ==========================================

    /**
     * Summarize a given text using AI.
     */
    public ChatResponse summarize(SummarizeRequest request) {
        log.info("Processing summarization: text length={}, maxWords={}", request.text().length(), request.maxWords());
        long start = System.currentTimeMillis();

        String prompt = String.format(
                "Summarize the following text in no more than %d words. Be concise and capture the key points:\n\n%s",
                request.maxWords(), request.text()
        );

        String response = chatClient.prompt()
                .system("You are a professional text summarizer. Provide clear, concise summaries.")
                .user(prompt)
                .call()
                .content();

        long elapsed = System.currentTimeMillis() - start;
        log.info("Summarization completed in {} ms", elapsed);

        return ChatResponse.of(
                response != null ? response : "Unable to generate summary",
                modelName,
                "summarize (text length: " + request.text().length() + ")",
                elapsed
        );
    }

    // ==========================================
    // 4. Health Check Helper
    // ==========================================

    /**
     * Simple check to verify AI model connectivity.
     */
    public boolean isModelAvailable() {
        try {
            Prompt prompt = new Prompt("Say OK");
            var response = ollamaChatModel.call(prompt);
            return response != null && response.getResult() != null;
        } catch (Exception e) {
            log.error("AI model health check failed: {}", e.getMessage());
            return false;
        }
    }
}
