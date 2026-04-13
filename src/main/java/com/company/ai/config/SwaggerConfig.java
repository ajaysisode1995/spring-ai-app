package com.company.ai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI configuration for API documentation.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Assistant Service API")
                        .version("1.0.0")
                        .description("""
                                Production-ready AI Assistant API powered by Spring AI and Ollama.
                                
                                ## Features
                                - **Chat**: Simple question/answer with AI
                                - **Conversation**: Multi-turn chat with context memory
                                - **Summarization**: Summarize long text into concise output
                                
                                ## Rate Limits
                                - 30 requests per minute per client (production)
                                """)
                        .contact(new Contact()
                                .name("AI Platform Team")
                                .email("ai-team@company.com"))
                        .license(new License()
                                .name("Internal Use Only")));
    }
}
