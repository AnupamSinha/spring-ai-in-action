package com.anupam.springai.rag.service;

import com.anupam.springai.rag.model.ChatResponse;
import com.anupam.springai.rag.model.DocumentReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RagServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private VectorStore vectorStore;

    private RagService ragService;

    @BeforeEach
    void setUp() {
        ragService = new RagService(chatClient, vectorStore);
    }

    @Test
    void searchSimilar_shouldReturnDocumentReferences() {
        // Given
        Document doc1 = new Document("Spring AI provides abstractions for AI models.",
                Map.of("source", "spring-ai-docs.pdf"));
        Document doc2 = new Document("RAG combines retrieval with generation.",
                Map.of("source", "rag-guide.pdf"));

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(doc1, doc2));

        // When
        List<DocumentReference> results = ragService.searchSimilar("What is Spring AI?", 5);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).source()).isEqualTo("spring-ai-docs.pdf");
        assertThat(results.get(0).snippet()).contains("Spring AI");
        assertThat(results.get(1).source()).isEqualTo("rag-guide.pdf");
    }

    @Test
    void searchSimilar_shouldReturnEmptyListWhenNoResults() {
        // Given
        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of());

        // When
        List<DocumentReference> results = ragService.searchSimilar("unknown topic", 5);

        // Then
        assertThat(results).isEmpty();
    }

    @Test
    void searchSimilar_shouldTruncateLongSnippets() {
        // Given
        String longText = "A".repeat(500);
        Document doc = new Document(longText, Map.of("source", "long-doc.pdf"));

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(doc));

        // When
        List<DocumentReference> results = ragService.searchSimilar("query", 5);

        // Then
        assertThat(results.get(0).snippet()).hasSizeLessThanOrEqualTo(203); // 200 + "..."
    }
}
