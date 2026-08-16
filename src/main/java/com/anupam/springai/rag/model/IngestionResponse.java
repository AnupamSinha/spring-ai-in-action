package com.anupam.springai.rag.model;

public record IngestionResponse(
        String message,
        int documentsIngested
) {}
