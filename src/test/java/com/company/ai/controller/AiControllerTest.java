package com.company.ai.controller;

import com.company.ai.dto.ChatResponse;
import com.company.ai.service.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AiService aiService;

    @Test
    void chatGet_ShouldReturnResponse() throws Exception {
        ChatResponse mockResp = ChatResponse.of("Hello! I'm here to help.", "llama3", "Hello", 150);
        when(aiService.chat(any())).thenReturn(mockResp);

        mockMvc.perform(get("/api/v1/ai/chat").param("message", "Hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("Hello! I'm here to help."))
                .andExpect(jsonPath("$.model").value("llama3"));
    }

    @Test
    void chatPost_WithValidRequest_ShouldReturnResponse() throws Exception {
        ChatResponse mockResp = ChatResponse.of("Spring Boot is a framework...", "llama3", "What is Spring Boot?", 200);
        when(aiService.chat(any())).thenReturn(mockResp);

        mockMvc.perform(post("/api/v1/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"What is Spring Boot?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").exists());
    }

    @Test
    void chatPost_WithBlankMessage_ShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void healthCheck_WhenModelAvailable_ShouldReturnUp() throws Exception {
        when(aiService.isModelAvailable()).thenReturn(true);

        mockMvc.perform(get("/api/v1/ai/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void healthCheck_WhenModelDown_ShouldReturn503() throws Exception {
        when(aiService.isModelAvailable()).thenReturn(false);

        mockMvc.perform(get("/api/v1/ai/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"));
    }
}
