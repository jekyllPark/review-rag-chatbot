package com.curious.rag.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG Context (질문 + 검색 결과)
 */
@Getter
@Builder
public class Context {
    private final String question;              // 원본 질문
    private final List<SearchResult> searchResults;  // 검색된 청크들
    private final float maxScore;               // 최고 유사도 점수

    /**
     * Threshold 기반 관련성 판단
     */
    public boolean isRelevant(float threshold) {
        return maxScore >= threshold && !searchResults.isEmpty();
    }

    /**
     * Context 텍스트 목록 추출
     */
    public List<String> getContextTexts() {
        return searchResults.stream()
                .map(SearchResult::getChunkText)
                .collect(Collectors.toList());
    }
}
