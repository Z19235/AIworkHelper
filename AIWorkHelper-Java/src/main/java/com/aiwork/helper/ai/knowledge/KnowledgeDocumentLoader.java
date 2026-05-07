package com.aiwork.helper.ai.knowledge;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * 按扩展名选择 PDF / DOCX / DOC / TXT 解析并分块，供知识库统一入库。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeDocumentLoader {

    private static final int DEFAULT_CHUNK = 500;
    private static final int DEFAULT_OVERLAP = 50;

    private final PDFProcessor pdfProcessor;
    private final DocxProcessor docxProcessor;
    private final PlainTextProcessor plainTextProcessor;

    public List<DocumentChunk> loadAndSplit(String filePath) throws IOException {
        return loadAndSplit(filePath, DEFAULT_CHUNK, DEFAULT_OVERLAP);
    }

    public List<DocumentChunk> loadAndSplit(String filePath, int chunkSize, int chunkOverlap) throws IOException {
        String lower = filePath.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) {
            return pdfProcessor.loadAndSplitPDF(filePath, chunkSize, chunkOverlap);
        }
        if (lower.endsWith(".docx")) {
            return docxProcessor.loadAndSplitDocx(filePath, chunkSize, chunkOverlap);
        }
        if (lower.endsWith(".doc")) {
            return docxProcessor.loadAndSplitDoc(filePath, chunkSize, chunkOverlap);
        }
        if (lower.endsWith(".txt")) {
            return plainTextProcessor.loadAndSplit(filePath, chunkSize, chunkOverlap);
        }
        throw new IOException("不支持的文件格式，请使用 PDF、DOCX、DOC 或 TXT: " + filePath);
    }

    /**
     * 读取全文用于会话级摘录（不建向量），超长截断。
     */
    public String readPlainTextPreview(String filePath, int maxChars) throws IOException {
        String lower = filePath.toLowerCase(Locale.ROOT);
        String full;
        if (lower.endsWith(".pdf")) {
            full = pdfProcessor.extractTextFromPDF(filePath);
        } else if (lower.endsWith(".docx")) {
            full = docxProcessor.extractPlainDocx(filePath);
        } else if (lower.endsWith(".doc")) {
            full = docxProcessor.extractPlainDoc(filePath);
        } else if (lower.endsWith(".txt")) {
            Path path = Path.of(filePath);
            try {
                full = Files.readString(path, StandardCharsets.UTF_8);
            } catch (MalformedInputException e) {
                full = Files.readString(path, Charset.forName("GBK"));
            }
        } else {
            throw new IOException("不支持的文件格式: " + filePath);
        }
        if (full == null) {
            full = "";
        }
        full = full.trim();
        if (full.length() <= maxChars) {
            return full;
        }
        return full.substring(0, maxChars) + "\n\n...(内容已截断，原文约 " + full.length() + " 字符)";
    }
}
