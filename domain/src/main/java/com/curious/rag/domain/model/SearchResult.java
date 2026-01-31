package com.curious.rag.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

/**
 * Vector Search 결과
 */
@Getter
@Builder
public class SearchResult {
    private final String documentId;      // review_id
    private final String chunkText;       // 검색된 텍스트
    private final float score;            // 유사도 점수 (0~1)
    private final int chunkIndex;         // 청크 순서
    private final Map<String, Object> metadata;  // 추가 메타데이터

    /**
     * Threshold 기반 관련성 판단
     */
    public boolean isRelevant(float threshold) {
        return score >= threshold;
    }
}
