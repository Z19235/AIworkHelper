package com.aiwork.helper.ai.knowledge;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Word 文档结构化解析。
 * 保留段落、表格与公式占位，便于知识库入库与检索。
 */
@Slf4j
@Component
public class DocxProcessor {

    private static final Pattern MATH_TEXT = Pattern.compile("<m:t[^>]*>([^<]*)</m:t>");

    public String extractPlainDocx(String filePath) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            throw new IOException("文件不存在: " + filePath);
        }
        try (InputStream in = new FileInputStream(f);
             XWPFDocument doc = new XWPFDocument(in)) {
            return extractStructuredText(doc);
        }
    }

    public List<DocumentChunk> loadAndSplitDocx(String filePath, int chunkSize, int chunkOverlap) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            throw new IOException("文件不存在: " + filePath);
        }

        String fullText;
        try (InputStream in = new FileInputStream(f);
             XWPFDocument doc = new XWPFDocument(in)) {
            fullText = extractStructuredText(doc);
        }

        if (fullText == null || fullText.trim().isEmpty()) {
            throw new IOException("DOCX 未提取到有效文本");
        }

        List<String> chunks = TextChunkSplitter.splitText(fullText.trim(), chunkSize, chunkOverlap);
        log.info("DOCX 分块完成，共 {} 块 {}", chunks.size(), filePath);
        return TextChunkSplitter.toDocumentChunks(chunks, filePath, "TEXT");
    }

    public List<DocumentChunk> loadAndSplitDoc(String filePath, int chunkSize, int chunkOverlap) throws IOException {
        if (!new File(filePath).exists()) {
            throw new IOException("文件不存在: " + filePath);
        }

        String text = extractPlainDoc(filePath);
        if (text == null || text.trim().isEmpty()) {
            throw new IOException("DOC 未提取到有效文本");
        }

        List<String> chunks = TextChunkSplitter.splitText(text.trim(), chunkSize, chunkOverlap);
        log.info("DOC 分块完成，共 {} 块 {}", chunks.size(), filePath);
        return TextChunkSplitter.toDocumentChunks(chunks, filePath, "TEXT");
    }

    public String extractPlainDoc(String filePath) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            throw new IOException("文件不存在: " + filePath);
        }
        try (FileInputStream in = new FileInputStream(f);
             HWPFDocument doc = new HWPFDocument(in);
             WordExtractor extractor = new WordExtractor(doc)) {
            return extractor.getText();
        }
    }

    private String extractStructuredText(XWPFDocument doc) {
        StringBuilder sb = new StringBuilder();
        for (IBodyElement el : doc.getBodyElements()) {
            if (el instanceof XWPFParagraph p) {
                String line = extractParagraphText(p);
                if (!line.isEmpty()) {
                    sb.append(line).append('\n');
                }
            } else if (el instanceof XWPFTable t) {
                sb.append("\n[DOCX_TABLE_BEGIN]\n");
                sb.append(tableToMarkdown(t));
                sb.append("[DOCX_TABLE_END]\n");
            }
        }
        return sb.toString();
    }

    private String extractParagraphText(XWPFParagraph p) {
        String plain = p.getText();
        if (plain == null) {
            plain = "";
        }
        plain = plain.trim();

        String xml = p.getCTP().xmlText();
        if (xml != null && (xml.contains("m:oMath") || xml.contains("m:oMathPara"))) {
            String math = extractMathPlainFromOmml(xml);
            if (!math.isEmpty()) {
                if (!plain.isEmpty()) {
                    plain = plain + " [MATH: " + math + " ]";
                } else {
                    plain = "[MATH: " + math + " ]";
                }
            } else if (plain.isEmpty()) {
                plain = "[MATH: OMML formula without readable text]";
            }
        }
        return plain;
    }

    private String extractMathPlainFromOmml(String xml) {
        StringBuilder out = new StringBuilder();
        Matcher m = MATH_TEXT.matcher(xml);
        while (m.find()) {
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(m.group(1).trim());
        }
        return out.toString();
    }

    private String tableToMarkdown(XWPFTable table) {
        StringBuilder md = new StringBuilder();
        List<XWPFTableRow> rows = table.getRows();
        if (rows.isEmpty()) {
            return "";
        }
        for (int r = 0; r < rows.size(); r++) {
            XWPFTableRow row = rows.get(r);
            StringBuilder line = new StringBuilder();
            int c = 0;
            for (XWPFTableCell cell : row.getTableCells()) {
                if (c++ > 0) {
                    line.append(" | ");
                }
                String cellText = cell.getText();
                if (cellText != null) {
                    line.append(cellText.replace('\n', ' ').replace("|", "\\|").trim());
                }
            }
            md.append(line).append('\n');
            if (r == 0) {
                int cols = row.getTableCells().size();
                for (int i = 0; i < cols; i++) {
                    if (i > 0) {
                        md.append(" | ");
                    }
                    md.append("---");
                }
                md.append('\n');
            }
        }
        return md.toString();
    }
}
