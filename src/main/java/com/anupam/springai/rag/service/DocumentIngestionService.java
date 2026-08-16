package com.anupam.springai.rag.service;

import com.anupam.springai.rag.model.IngestionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentIngestionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Ingest all PDF documents from the classpath documents/ folder.
     */
    public IngestionResponse ingestDocuments() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath:documents/*.pdf");

        if (resources.length == 0) {
            return new IngestionResponse("No PDF documents found in classpath:documents/", 0);
        }

        List<Document> allDocuments = new ArrayList<>();

        for (Resource resource : resources) {
            log.info("Ingesting document: {}", resource.getFilename());
            List<Document> documents = readAndSplitDocument(resource);
            allDocuments.addAll(documents);
        }

        vectorStore.add(allDocuments);
        log.info("Ingested {} document chunks into vector store", allDocuments.size());

        return new IngestionResponse(
                "Successfully ingested " + resources.length + " document(s)",
                allDocuments.size()
        );
    }

    /**
     * Ingest a single document resource.
     */
    public IngestionResponse ingestDocument(Resource resource) {
        log.info("Ingesting single document: {}", resource.getFilename());
        List<Document> documents = readAndSplitDocument(resource);
        vectorStore.add(documents);

        return new IngestionResponse(
                "Ingested: " + resource.getFilename(),
                documents.size()
        );
    }

    private List<Document> readAndSplitDocument(Resource resource) {
        // Read PDF pages
        PagePdfDocumentReader reader = new PagePdfDocumentReader(resource);
        List<Document> rawDocuments = reader.read();

        // Split into smaller chunks for better retrieval
        TokenTextSplitter splitter = new TokenTextSplitter(
                800,    // default chunk size in tokens
                350,    // overlap to maintain context continuity
                5,      // minimum chunk size
                10000,  // max allowed chunk size
                true    // keep separator
        );

        return splitter.apply(rawDocuments);
    }
}
