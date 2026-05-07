package com.aiwork.helper.ai.knowledge;

import lombok.Data;

/**
 * 统一向量入库文档块（PDF / DOCX / TXT 等来源）。
 */
@Data
public class DocumentChunk {

    private String content;
    private String source;
    private int chunkIndex;
    private float[] embedding;

    /**
     * 可选：TEXT / TABLE / MATH，便于检索展示或后续重排序。
     */
    private String contentType;

    public DocumentChunk() {
    }

    public DocumentChunk(String content, String source, int chunkIndex) {
        this.content = content;
        this.source = source;
        this.chunkIndex = chunkIndex;
    }

    public DocumentChunk(String content, String source, int chunkIndex, String contentType) {
        this.content = content;
        this.source = source;
        this.chunkIndex = chunkIndex;
        this.contentType = contentType;
    }
}
