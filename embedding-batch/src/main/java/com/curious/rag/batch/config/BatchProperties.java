package com.curious.rag.batch.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "batch")
public class BatchProperties {

    /**
     * 청크 크기 (토큰 수)
     */
    private int chunkSize = 500;

    /**
     * 청크 overlap (토큰 수)
     */
    private int chunkOverlap = 100;

    /**
     * 임베딩 API 배치 크기
     */
    private int embeddingBatchSize = 100;

    /**
     * 임베딩 버전
     */
    private String embeddingVersion = "v1";

    /**
     * 실패 시 재시도 횟수
     */
    private int maxRetries = 3;
}
