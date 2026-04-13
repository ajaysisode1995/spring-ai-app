package com.company.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for simple chat interactions.
 */
public record ChatRequest(

        @NotBlank(message = "Message cannot be blank")
        @Size(max = 4000, message = "Message cannot exceed 4000 characters")
        String message,

        String systemPrompt,

        Double temperature
) {
    /**
     * Compact constructor with defaults.
     */
    public ChatRequest {
        if (temperature == null) temperature = 0.7;
    }
}
