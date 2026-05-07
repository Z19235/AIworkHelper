package com.aiwork.helper.ai.tools;

import com.aiwork.helper.ai.knowledge.KnowledgeDocumentLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 会话级文档：不写入向量库，仅按最近上传文件提供正文摘录，供针对单文件的问答。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionDocumentTools {

    private static final int EXCERPT_MAX_CHARS = 12000;

    private final KnowledgeDocumentLoader knowledgeDocumentLoader;

    @Tool(description = "从用户最近一次上传的文档中提取正文摘录（不写入知识库），用于针对该文件内容的问答。用户刚上传文件并询问文件条款、公式、表格含义等时使用。")
    public String excerptLatestUploadedDocument() {
        String userId = TodoTools.getCurrentUserId();
        if (userId == null) {
            return "无法识别当前用户。";
        }
        var files = FileTools.getUploadedFiles(userId);
        if (files == null || files.isEmpty()) {
            return "当前没有记录到上传文件，请先上传 PDF、DOCX 或 TXT。";
        }
        var latest = files.get(files.size() - 1);
        String filePath = latest.getFilePath();
        File file = new File(filePath);
        if (!file.isAbsolute()) {
            filePath = new File(System.getProperty("user.dir"), filePath).getAbsolutePath();
        }
        if (!new File(filePath).exists()) {
            return "文件不存在: " + filePath;
        }
        try {
            String excerpt = knowledgeDocumentLoader.readPlainTextPreview(filePath, EXCERPT_MAX_CHARS);
            return String.format("文档摘录（文件「%s」，最多约 %d 字符）:\n%s",
                    latest.getOriginalName(), EXCERPT_MAX_CHARS, excerpt);
        } catch (Exception e) {
            log.error("会话文档摘录失败", e);
            return "读取文档失败: " + e.getMessage();
        }
    }
}
