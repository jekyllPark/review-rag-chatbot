package com.curious.rag.api.application.service;

import com.curious.rag.api.config.RagProperties;
import com.curious.rag.domain.model.SearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ThresholdValidator {

    private final RagProperties ragProperties;

    /**
     * 검색 결과가 충분히 관련성이 있는지 판단
     */
    public boolean isRelevant(List<SearchResult> searchResults) {
        if (searchResults == null || searchResults.isEmpty()) {
            log.debug("검색 결과 없음 → 관련성 없음");
            return false;
        }

        float threshold = ragProperties.getRelevanceThreshold();
        float maxScore = calculateMaxScore(searchResults);

        boolean isRelevant = maxScore >= threshold;

        log.debug("최고 점수: {}, Threshold: {}, 관련성: {}",
                maxScore, threshold, isRelevant);

        return isRelevant;
    }

    /**
     * 검색 결과 중 최고 점수 추출
     */
    public float calculateMaxScore(List<SearchResult> searchResults) {
        return searchResults.stream()
                .map(SearchResult::getScore)
                .max(Float::compare)
                .orElse(0f);
    }

    /**
     * Threshold 이상의 결과만 필터링
     */
    public List<SearchResult> filterByThreshold(List<SearchResult> searchResults) {
        float threshold = ragProperties.getRelevanceThreshold();

        return searchResults.stream()
                .filter(result -> result.getScore() >= threshold)
                .collect(Collectors.toList());
    }
}