package com.aiwork.helper.ai.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 油气工程常用单位换算（规则计算，不调用 LLM）。
 */
@Slf4j
@Component
public class EngineeringUnitTools {

    private static final Pattern NUM = Pattern.compile("([-+]?[\\d.]+)");

    @Tool(description = "油气集输工程常用单位换算：压力(MPa, bar, psi, kPa)、长度(m, ft, in, mm)、摄氏与华氏温度。用户询问单位换算时使用。")
    public String convertOilGasUnits(
            @ToolParam(description = "自然语言或简短表达式，如：1 MPa 转 psi、100℃ 转华氏度") String request
    ) {
        if (request == null || request.trim().isEmpty()) {
            return help();
        }
        String q = request.toLowerCase(Locale.ROOT).trim();
        log.info("Tool调用 - convertOilGasUnits: {}", request);

        try {
            if (q.contains("mpa") && (q.contains("psi") || q.contains("磅"))) {
                double v = firstNumber(q, 1.0);
                double psi = v * 145.03773773020923;
                return String.format(Locale.ROOT, "%.6g MPa = %.6g psi（1 MPa ≈ 145.038 psi）", v, psi);
            }
            if ((q.contains("psi") || q.contains("磅")) && q.contains("mpa")) {
                double v = firstNumber(q, 1.0);
                double mpa = v / 145.03773773020923;
                return String.format(Locale.ROOT, "%.6g psi = %.6g MPa", v, mpa);
            }
            if (q.contains("bar") && q.contains("mpa")) {
                double v = firstNumber(q, 1.0);
                if (q.indexOf("bar") < q.indexOf("mpa")) {
                    return String.format(Locale.ROOT, "%.6g bar = %.6g MPa（1 bar = 0.1 MPa）", v, v * 0.1);
                }
                return String.format(Locale.ROOT, "%.6g MPa = %.6g bar", v, v * 10.0);
            }
            if (q.contains("kpa") && q.contains("mpa")) {
                double v = firstNumber(q, 1000.0);
                if (q.indexOf("kpa") < q.indexOf("mpa")) {
                    return String.format(Locale.ROOT, "%.6g kPa = %.6g MPa", v, v / 1000.0);
                }
                return String.format(Locale.ROOT, "%.6g MPa = %.6g kPa", v, v * 1000.0);
            }
            if (q.contains("米") && (q.contains("英尺") || q.contains("ft"))) {
                double v = firstNumber(q, 1.0);
                int iM = q.indexOf("米");
                int iFt = q.contains("英尺") ? q.indexOf("英尺") : q.indexOf("ft");
                if (iFt >= 0 && iM >= 0 && iFt < iM) {
                    return String.format(Locale.ROOT, "%.6g ft ≈ %.6g m", v, v / 3.280839895013123);
                }
                return String.format(Locale.ROOT, "%.6g m = %.6g ft", v, v * 3.280839895013123);
            }
            if (q.contains("℃") || q.contains("°c") || q.contains("摄氏")) {
                if (q.contains("℉") || q.contains("°f") || q.contains("华氏")) {
                    double c = firstNumber(q, 0.0);
                    double f = c * 9.0 / 5.0 + 32.0;
                    return String.format(Locale.ROOT, "%.4g ℃ = %.4g ℉", c, f);
                }
            }
            if (q.contains("℉") || q.contains("°f") || q.contains("华氏")) {
                double f = firstNumber(q, 32.0);
                double c = (f - 32.0) * 5.0 / 9.0;
                return String.format(Locale.ROOT, "%.4g ℉ = %.4g ℃", f, c);
            }
        } catch (Exception e) {
            log.warn("单位换算解析失败: {}", e.getMessage());
        }
        return help();
    }

    private static double firstNumber(String q, double defaultVal) {
        Matcher m = NUM.matcher(q);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return defaultVal;
    }

    private static String help() {
        return """
                请用自然语言描述换算，例如：
                - 1 MPa 等于多少 psi
                - 10 bar 换 MPa
                - 100 摄氏度转华氏度
                - 100 米等于多少英尺
                常用系数：1 MPa ≈ 145.038 psi；1 bar = 0.1 MPa；1 m = 3.28084 ft；℉ = ℃×9/5+32。
                """;
    }
}
