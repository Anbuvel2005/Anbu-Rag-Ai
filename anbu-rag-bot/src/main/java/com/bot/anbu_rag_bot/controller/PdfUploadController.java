package com.bot.anbu_rag_bot.controller;

import java.security.MessageDigest;
import java.util.*;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin
public class PdfUploadController {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbc;

    public PdfUploadController(VectorStore vectorStore, JdbcTemplate jdbc) {
        this.vectorStore = vectorStore;
        this.jdbc = jdbc;

        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS uploaded_files_v2 (
                file_hash VARCHAR(64) PRIMARY KEY,
                filename VARCHAR(255)
            )
        """);
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws Exception {

        if (file.isEmpty() || file.getOriginalFilename() == null
                || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            return "Invalid PDF file";
        }

        byte[] bytes = file.getBytes();
        String name = file.getOriginalFilename();

        String hash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(bytes));

        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM uploaded_files_v2 WHERE file_hash=?",
                Integer.class, hash);

        if (count != null && count > 0) return "PDF already uploaded";

        var reader = new PagePdfDocumentReader(new ByteArrayResource(bytes));
        List<Document> pages = reader.read();
        List<Document> chunks = new ArrayList<>();

        for (Document page : pages) {
            String text = page.getText();
            if (text == null || text.isBlank()) continue;

            for (int i = 0; i < text.length(); i += 1050) {
                String part = text.substring(i, Math.min(i + 1200, text.length()));

                chunks.add(new Document(part, Map.of(
                        "source", name,
                        "page", pages.indexOf(page) + 1
                )));
            }
        }

        if (chunks.isEmpty()) return "No readable text found";

        vectorStore.add(chunks);

        jdbc.update(
                "INSERT INTO uploaded_files_v2 VALUES (?, ?)",
                hash, name);

        return "PDF uploaded! Chunks: " + chunks.size();
    }
}