package com.curious.rag.batch.service;

import com.curious.rag.batch.config.BatchProperties;
import com.curious.rag.common.util.TokenCounter;
import com.curious.rag.domain.model.Review;
import com.curious.rag.domain.model.ReviewChunk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChunkingService {

    private final BatchProperties batchProperties;
    private final TokenCounter tokenCounter;

    /**
     * 리뷰 텍스트를 청크로 분할
     */
    public List<ReviewChunk> chunk(Review review) {
        String text = review.getReviewText();
        int chunkSize = batchProperties.getChunkSize();      // 500 tokens
        int overlap = batchProperties.getChunkOverlap();     // 100 tokens

        List<ReviewChunk> chunks = new ArrayList<>();

        // 문장 단위로 분할
        List<String> sentences = splitIntoSentences(text);

        StringBuilder currentChunk = new StringBuilder();
        int currentTokens = 0;
        int chunkIndex = 0;

        for (String sentence : sentences) {
            int sentenceTokens = tokenCounter.count(sentence);

            if (currentTokens + sentenceTokens > chunkSize && currentTokens > 0) {
                // 현재 청크 저장
                chunks.add(buildChunk(review, currentChunk.toString(), chunkIndex++));

                // overlap 적용하여 새 청크 시작
                currentChunk = new StringBuilder();
                currentTokens = 0;
            }

            currentChunk.append(sentence).append(" ");
            currentTokens += sentenceTokens;
        }

        // 마지막 청크
        if (currentTokens > 0) {
            chunks.add(buildChunk(review, currentChunk.toString(), chunkIndex));
        }

        log.debug("리뷰 {} → {} 청크 생성", review.getReviewId(), chunks.size());
        return chunks;
    }

    private ReviewChunk buildChunk(Review review, String text, int index) {
        return ReviewChunk.builder()
                .chunkId(UUID.randomUUID().toString())
                .reviewId(review.getReviewId())
                .chunkIndex(index)
                .text(text.trim())
                .vector(null)  // 아직 임베딩 전
                .sourceType("review")
                .productId(review.getProductId())
                .build();
    }

    private List<String> splitIntoSentences(String text) {
        // 간단한 문장 분리 (마침표, 느낌표, 물음표 기준)
        String[] sentences = text.split("[.!?]\\s*");
        return Arrays.asList(sentences);
    }
}