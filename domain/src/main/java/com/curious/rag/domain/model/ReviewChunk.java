package com.curious.rag.domain.model;

import lombok.Builder;
import lombok.Getter;

/**
 * 리뷰 청크 (임베딩 단위)
 */
@Getter
@Builder
public class ReviewChunk {
    private final String chunkId;         // UUID
    private final String reviewId;        // 원본 리뷰 ID
    private final int chunkIndex;         // 청크 순서 (0부터 시작)
    private final String text;            // 청크 텍스트
    private final float[] vector;         // 임베딩 벡터
    private final String sourceType;      // "review" 등
    private final String productId;       // 제품 ID (메타데이터)
}
