package com.aiwork.helper.ai.knowledge;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 纯文本文件分块入库。
 */
@Slf4j
@Component
public class PlainTextProcessor {

    public List<DocumentChunk> loadAndSplit(String filePath, int chunkSize, int chunkOverlap) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new IOException("文件不存在: " + filePath);
        }

        String text;
        try {
            text = Files.readString(path, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            text = Files.readString(path, Charset.forName("GBK"));
        }

        if (text == null || text.trim().isEmpty()) {
            throw new IOException("TXT 文件中没有有效文本内容");
        }

        String cleaned = text.trim();
        List<String> chunks = TextChunkSplitter.splitText(cleaned, chunkSize, chunkOverlap);
        log.info("TXT 分块完成，共 {} 块: {}", chunks.size(), filePath);
        return TextChunkSplitter.toDocumentChunks(chunks, filePath, "TEXT");
    }
}
