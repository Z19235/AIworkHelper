package com.aiwork.helper.ai.knowledge;

import java.util.ArrayList;
import java.util.List;

/**
 * 对 PDF 纯文本做启发式表格增强：将连续多列对齐行收敛为「表格块」，便于向量检索。
 */
public final class TableLikeTextEnhancer {

    private TableLikeTextEnhancer() {
    }

    public static String enhance(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String[] lines = text.split("\r?\n");
        StringBuilder sb = new StringBuilder();
        List<String> tableBuffer = new ArrayList<>();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                flushTable(sb, tableBuffer);
                sb.append('\n');
                continue;
            }
            String[] cols = trimmed.split("\\s{2,}|\t");
            if (cols.length >= 2) {
                tableBuffer.add(trimmed);
            } else {
                flushTable(sb, tableBuffer);
                sb.append(line).append('\n');
            }
        }
        flushTable(sb, tableBuffer);
        return sb.toString();
    }

    private static void flushTable(StringBuilder sb, List<String> tableBuffer) {
        if (tableBuffer.isEmpty()) {
            return;
        }
        if (tableBuffer.size() < 2) {
            for (String l : tableBuffer) {
                sb.append(l).append('\n');
            }
            tableBuffer.clear();
            return;
        }
        sb.append("\n【表格块_PDF启发式】\n");
        for (String row : tableBuffer) {
            String[] cols = row.split("\\s{2,}|\t");
            sb.append(String.join(" | ", cols)).append('\n');
        }
        sb.append('\n');
        tableBuffer.clear();
    }
}
