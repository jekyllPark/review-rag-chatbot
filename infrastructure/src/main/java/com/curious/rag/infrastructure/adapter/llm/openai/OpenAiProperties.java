package com.curious.rag.infrastructure.adapter.llm.openai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "openai")
public class OpenAiProperties {

    /**
     * OpenAI API Key
     */
    private String apiKey;

    /**
     * Chat Completion 모델
     */
    private String chatModel = "gpt-4o-mini";

    /**
     * Embedding 모델
     */
    private String embeddingModel = "text-embedding-3-small";

    /**
     * API 타임아웃 (초)
     */
    private int timeout = 30;
}
