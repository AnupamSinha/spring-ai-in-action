package com.anupam.springai.rag.controller;

import com.anupam.springai.rag.model.ChatResponse;
import com.anupam.springai.rag.model.DocumentReference;
import com.anupam.springai.rag.model.IngestionResponse;
import com.anupam.springai.rag.service.DocumentIngestionService;
import com.anupam.springai.rag.service.RagService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RagController.class)
class RagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RagService ragService;

    @MockBean
    private DocumentIngestionService ingestionService;

    @Test
    void chat_shouldReturnAnswer() throws Exception {
        // Given
        ChatResponse response = ChatResponse.of(
                "Spring AI is a framework for building AI applications.",
                List.of(new DocumentReference("docs.pdf", "Spring AI provides..."))
        );
        when(ragService.ask(anyString())).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"question": "What is Spring AI?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Spring AI is a framework for building AI applications."))
                .andExpect(jsonPath("$.sources").isArray())
                .andExpect(jsonPath("$.sources[0].source").value("docs.pdf"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void chat_shouldRejectEmptyQuestion() throws Exception {
        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"question": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void chat_shouldRejectMissingQuestion() throws Exception {
        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void search_shouldReturnDocumentReferences() throws Exception {
        // Given
        List<DocumentReference> refs = List.of(
                new DocumentReference("spring.pdf", "Spring framework..."),
                new DocumentReference("ai.pdf", "AI models...")
        );
        when(ragService.searchSimilar(anyString(), anyInt())).thenReturn(refs);

        // When & Then
        mockMvc.perform(get("/api/v1/search")
                        .param("query", "Spring AI")
                        .param("topK", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].source").value("spring.pdf"));
    }

    @Test
    void ingest_shouldReturnCreatedStatus() throws Exception {
        // Given
        when(ingestionService.ingestDocuments())
                .thenReturn(new IngestionResponse("Successfully ingested 2 document(s)", 45));

        // When & Then
        mockMvc.perform(post("/api/v1/ingest"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Successfully ingested 2 document(s)"))
                .andExpect(jsonPath("$.documentsIngested").value(45));
    }
}
