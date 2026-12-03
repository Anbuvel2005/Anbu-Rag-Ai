package com.bot.anbu_rag_bot.controller;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final VectorStore vectorStore;

    public DocumentController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostMapping
    public String addDocument(@RequestBody String content) {

        Document document = new Document(content);

        vectorStore.add(List.of(document));

        return "Document stored successfully in PGVector!";
    }
}