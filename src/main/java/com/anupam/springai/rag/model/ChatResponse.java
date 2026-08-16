package com.anupam.springai.rag.model;

import java.time.LocalDateTime;
import java.util.List;

public record ChatResponse(
        String answer,
        List<DocumentReference> sources,
        LocalDateTime timestamp
) {
    public static ChatResponse of(String answer, List<DocumentReference> sources) {
        return new ChatResponse(answer, sources, LocalDateTime.now());
    }
}
