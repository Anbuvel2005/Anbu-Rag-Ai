
package com.bot.anbu_rag_bot.controller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ChatController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public ChatController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {

        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(message)
                        .topK(15)
                        .build()
        );

        if (docs.isEmpty()) {
            return "No relevant information found in the documents.";
        }

        String context = docs.stream()
                .map(Document::getText)
                .reduce("", (a, b) -> a + "\n" + b);

        return chatClient.prompt()
                .system("Answer using only the given context. If the answer is not present, say so.")
                .user("Context:\n" + context + "\n\nQuestion: " + message)
                .call()
                .content();
    }

    @GetMapping("/search")
    public List<Document> search(@RequestParam String message) {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(message)
                        .topK(5)
                        .build()
        );
    }
}
