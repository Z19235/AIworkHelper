package com.aiwork.helper.ai.knowledge;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF 文件处理器：提取文本、启发式表格增强、分块。
 */
@Slf4j
@Component
public class PDFProcessor {

    public String extractTextFromPDF(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("文件不存在: " + filePath);
        }

        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);

            if (text == null || text.trim().isEmpty()) {
                throw new IOException("PDF文件中没有提取到有效文本内容（若为扫描件需 OCR）");
            }

            String cleanedText = cleanText(text);
            String withTables = TableLikeTextEnhancer.enhance(cleanedText);

            log.info("PDF文本提取成功，总页数: {}, 清洗后长度: {} 字符",
                    document.getNumberOfPages(), withTables.length());

            return withTables;
        }
    }

    private String cleanText(String text) {
        text = text.trim();
        String[] lines = text.split("\n");
        List<String> cleanedLines = new ArrayList<>();
        boolean prevEmpty = false;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                if (!prevEmpty) {
                    cleanedLines.add("");
                    prevEmpty = true;
                }
            } else {
                cleanedLines.add(line);
                prevEmpty = false;
            }
        }

        return String.join("\n", cleanedLines);
    }

    public List<DocumentChunk> loadAndSplitPDF(String filePath, int chunkSize, int chunkOverlap) throws IOException {
        String text = extractTextFromPDF(filePath);
        List<String> chunks = TextChunkSplitter.splitText(text, chunkSize, chunkOverlap);

        List<DocumentChunk> documents = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk doc = new DocumentChunk(chunks.get(i), filePath, i, "TEXT");
            documents.add(doc);
        }

        log.info("PDF分割完成，共生成 {} 个文档块", documents.size());
        return documents;
    }
}
