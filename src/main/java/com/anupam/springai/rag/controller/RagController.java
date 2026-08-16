package com.anupam.springai.rag.controller;

import com.anupam.springai.rag.model.ChatRequest;
import com.anupam.springai.rag.model.ChatResponse;
import com.anupam.springai.rag.model.DocumentReference;
import com.anupam.springai.rag.model.IngestionResponse;
import com.anupam.springai.rag.service.DocumentIngestionService;
import com.anupam.springai.rag.service.RagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RagController {

    private final RagService ragService;
    private final DocumentIngestionService ingestionService;

    public RagController(RagService ragService, DocumentIngestionService ingestionService) {
        this.ragService = ragService;
        this.ingestionService = ingestionService;
    }

    /**
     * Ask a question - uses RAG to retrieve context and generate an answer.
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = ragService.ask(request.question());
        return ResponseEntity.ok(response);
    }

    /**
     * Search for similar documents without generating an answer.
     */
    @GetMapping("/search")
    public ResponseEntity<List<DocumentReference>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int topK) {
        List<DocumentReference> results = ragService.searchSimilar(query, topK);
        return ResponseEntity.ok(results);
    }

    /**
     * Trigger document ingestion from classpath:documents/ folder.
     */
    @PostMapping("/ingest")
    public ResponseEntity<IngestionResponse> ingestDocuments() throws IOException {
        IngestionResponse response = ingestionService.ingestDocuments();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
