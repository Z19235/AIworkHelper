package com.aiwork.helper.ai.knowledge;

import java.util.ArrayList;
import java.util.List;

/**
 * 纯文本分块，供 PDF / DOCX / TXT 等复用。
 */
public final class TextChunkSplitter {

    private TextChunkSplitter() {
    }

    public static List<String> splitText(String text, int chunkSize, int chunkOverlap) {
        if (chunkSize <= 0) {
            chunkSize = 1000;
        }
        if (chunkOverlap < 0) {
            chunkOverlap = 0;
        }

        List<String> chunks = new ArrayList<>();
        int textLen = text.length();
        int start = 0;

        while (start < textLen) {
            int end = Math.min(start + chunkSize, textLen);
            String chunk = text.substring(start, end).trim();

            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end >= textLen) {
                break;
            }
            start = end - chunkOverlap;
            if (start < 0) {
                start = 0;
            }
        }

        return chunks;
    }

    public static List<DocumentChunk> toDocumentChunks(List<String> chunkStrings, String source, String defaultContentType) {
        List<DocumentChunk> documents = new ArrayList<>();
        for (int i = 0; i < chunkStrings.size(); i++) {
            DocumentChunk doc = new DocumentChunk(chunkStrings.get(i), source, i, defaultContentType);
            documents.add(doc);
        }
        return documents;
    }
}
