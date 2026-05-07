package com.aiwork.helper.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI provider configuration checks.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AIConfig {

    private final DashScopeProperties dashScopeProperties;

    @Bean
    public String dashScopeInfo() {
        String apiKey = dashScopeProperties.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("DashScope API Key 未配置，请设置环境变量 DASHSCOPE_API_KEY 后重启服务");
        }

        log.info("DashScope 配置已加载");
        log.info("  - API Key: {}****", mask(apiKey));
        log.info("  - Base URL: {}", dashScopeProperties.getBaseUrl());
        log.info("  - Chat Model: {}", dashScopeProperties.getChat().getModel());
        log.info("  - Embedding Model: {}", dashScopeProperties.getEmbedding().getModel());
        log.info("  - Temperature: {}", dashScopeProperties.getChat().getTemperature());
        return "DashScope 配置完成";
    }

    private String mask(String value) {
        int visible = Math.min(10, value.length());
        return value.substring(0, visible);
    }
}
