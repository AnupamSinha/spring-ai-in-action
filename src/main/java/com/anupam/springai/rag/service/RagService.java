package com.anupam.springai.rag.service;

import com.anupam.springai.rag.model.ChatResponse;
import com.anupam.springai.rag.model.DocumentReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    /**
     * Answer a question using RAG - retrieves relevant documents from the vector store
     * and uses them as context for the LLM.
     */
    public ChatResponse ask(String question) {
        log.debug("Processing question: {}", question);

        // Build the QuestionAnswerAdvisor with search configuration
        QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .similarityThreshold(0.7)
                        .topK(5)
                        .build())
                .build();

        // Call the model with RAG advisor
        org.springframework.ai.chat.model.ChatResponse aiResponse = chatClient.prompt()
                .advisors(qaAdvisor)
                .user(question)
                .call()
                .chatResponse();

        String answer = aiResponse.getResult().getOutput().getText();

        // Retrieve the relevant documents used for context
        List<DocumentReference> sources = retrieveSourceReferences(question);

        log.debug("Generated answer with {} source references", sources.size());
        return ChatResponse.of(answer, sources);
    }

    /**
     * Perform similarity search to find relevant documents (for transparency).
     */
    public List<DocumentReference> searchSimilar(String query, int topK) {
        List<Document> results = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .similarityThreshold(0.7)
                        .build()
        );

        return results.stream()
                .map(doc -> new DocumentReference(
                        doc.getMetadata().getOrDefault("source", "unknown").toString(),
                        truncate(doc.getText(), 200)
                ))
                .toList();
    }

    private List<DocumentReference> retrieveSourceReferences(String question) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .similarityThreshold(0.7)
                        .build()
        );

        return docs.stream()
                .map(doc -> new DocumentReference(
                        doc.getMetadata().getOrDefault("source", "unknown").toString(),
                        truncate(doc.getText(), 150)
                ))
                .toList();
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}
