package com.curious.rag.api.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "rag")
public class RagProperties {

    /**
     * Vector Search topK
     */
    private int topK = 5;

    /**
     * 관련성 판단 Threshold (0.0 ~ 1.0)
     */
    private float relevanceThreshold = 0.7f;

    /**
     * Context 최대 토큰 수
     */
    private int maxContextTokens = 2000;

    /**
     * LLM temperature
     */
    private float llmTemperature = 0.7f;

    /**
     * LLM max tokens
     */
    private int llmMaxTokens = 500;
}