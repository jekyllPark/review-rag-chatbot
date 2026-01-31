package com.curious.rag.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 리뷰 도메인 모델
 */
@Getter
@Builder
public class Review {
    private final String reviewId;
    private final String productId;
    private final String userId;
    private final int rating;              // 1~5
    private final String reviewText;       // 리뷰 본문
    private final LocalDateTime createdAt;

    // 임베딩 관련 필드
    private final String embeddingStatus;  // "pending", "embedded", "failed"
    private final String embeddingModel;   // "text-embedding-3-small"
    private final String embeddingVersion; // "v1"
    private final LocalDateTime lastEmbeddedAt;

    /**
     * 임베딩 필요 여부 판단
     */
    public boolean needsEmbedding() {
        return embeddingStatus == null
                || "pending".equals(embeddingStatus)
                || "failed".equals(embeddingStatus);
    }
}