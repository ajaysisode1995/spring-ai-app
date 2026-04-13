package com.company.ai.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for chat interactions.
 */
public record ChatResponse(
        String response,
        String model,
        String prompt,
        long processingTimeMs,
        LocalDateTime timestamp
) {
    public static ChatResponse of(String response, String model, String prompt, long processingTimeMs) {
        return new ChatResponse(response, model, prompt, processingTimeMs, LocalDateTime.now());
    }
}
