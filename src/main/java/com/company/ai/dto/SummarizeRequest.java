package com.company.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for text summarization.
 */
public record SummarizeRequest(

        @NotBlank(message = "Text cannot be blank")
        @Size(max = 10000, message = "Text cannot exceed 10000 characters")
        String text,

        Integer maxWords
) {
    public SummarizeRequest {
        if (maxWords == null) maxWords = 100;
    }
}
