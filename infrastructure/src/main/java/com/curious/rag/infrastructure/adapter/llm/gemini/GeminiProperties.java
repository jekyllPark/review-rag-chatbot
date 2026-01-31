package com.curious.rag.infrastructure.adapter.llm.gemini;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Getter
@Configuration
public class GeminiProperties {

    /**
     * Gemini API Key
     */
    @Value("${gemini.apiKey:}")
    private String apiKey;

    /**
     * Chat 모델
     */
    @Value("${gemini.chatModel:gemini-1.5-flash}")
    private String chatModel;

    /**
     * Embedding 모델
     */
    @Value("${gemini.embeddingModel:text-embedding-004}")
    private String embeddingModel;

    /**
     * API 타임아웃 (초)
     */
    @Value("${gemini.timeout:30}")
    private int timeout;

    /**
     * API Base URL
     */
    @Value("${gemini.baseUrl:https://generativelanguage.googleapis.com}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        log.info("GeminiProperties initialized - API Key length: {}, Chat Model: {}, Embedding Model: {}",
                apiKey != null ? apiKey.length() : 0,
                chatModel,
                embeddingModel);
    }
}
