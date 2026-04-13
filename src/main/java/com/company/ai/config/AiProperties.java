package com.company.ai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Application-level AI configuration properties.
 */
@Configuration
public class AiProperties {

    @Value("${app.ai.default-system-prompt:You are a helpful AI assistant.}")
    private String defaultSystemPrompt;

    @Value("${app.ai.max-conversation-history:20}")
    private int maxConversationHistory;

    @Value("${app.ai.response-timeout-seconds:120}")
    private int responseTimeoutSeconds;

    @Value("${app.rate-limit.requests-per-minute:30}")
    private int requestsPerMinute;

    @Value("${app.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;

    public String getDefaultSystemPrompt() { return defaultSystemPrompt; }
    public int getMaxConversationHistory() { return maxConversationHistory; }
    public int getResponseTimeoutSeconds() { return responseTimeoutSeconds; }
    public int getRequestsPerMinute() { return requestsPerMinute; }
    public boolean isRateLimitEnabled() { return rateLimitEnabled; }
}
