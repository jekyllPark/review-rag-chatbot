package com.curious.rag.api.application.service;

import com.curious.rag.api.config.RagProperties;
import com.curious.rag.common.util.TokenCounter;
import com.curious.rag.domain.model.Context;
import com.curious.rag.domain.model.SearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContextBuilder {

    private final RagProperties ragProperties;
    private final TokenCounter tokenCounter;
    private final ThresholdValidator thresholdValidator;

    /**
     * RAG Context 구성
     */
    public Context buildContext(String question, List<SearchResult> searchResults) {
        // Threshold 이상만 필터링
        List<SearchResult> filteredResults = thresholdValidator.filterByThreshold(searchResults);

        // Context 길이 제한 적용
        List<SearchResult> limitedResults = limitContextLength(filteredResults);

        float maxScore = thresholdValidator.calculateMaxScore(limitedResults);

        Context context = Context.builder()
                .question(question)
                .searchResults(limitedResults)
                .maxScore(maxScore)
                .build();

        log.debug("Context 구성: {} 청크 (최고 점수: {})",
                limitedResults.size(), maxScore);

        return context;
    }

    /**
     * Context 길이 제한 (토큰 수 기준)
     */
    private List<SearchResult> limitContextLength(List<SearchResult> results) {
        int maxContextTokens = ragProperties.getMaxContextTokens();
        List<SearchResult> limited = new ArrayList<>();
        int totalTokens = 0;

        for (SearchResult result : results) {
            int tokens = tokenCounter.count(result.getChunkText());

            if (totalTokens + tokens > maxContextTokens) {
                log.debug("Context 길이 제한 도달: {} 토큰 (최대: {})",
                        totalTokens, maxContextTokens);
                break;
            }

            limited.add(result);
            totalTokens += tokens;
        }

        return limited;
    }
}