package com.curious.rag.batch.service;

import com.curious.rag.batch.config.BatchProperties;
import com.curious.rag.domain.model.ReviewChunk;
import com.curious.rag.domain.port.embedding.EmbeddingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingPort embeddingPort;
    private final BatchProperties batchProperties;

    /**
     * 청크 목록을 임베딩 (배치 처리로 API 호출 최적화)
     */
    public List<ReviewChunk> embedChunks(List<ReviewChunk> chunks) {
        List<ReviewChunk> result = new ArrayList<>();
        int batchSize = batchProperties.getEmbeddingBatchSize();  // 100

        // 배치 단위로 분할 처리
        for (int i = 0; i < chunks.size(); i += batchSize) {
            int end = Math.min(i + batchSize, chunks.size());
            List<ReviewChunk> batch = chunks.subList(i, end);

            List<ReviewChunk> embeddedBatch = embedBatch(batch);
            result.addAll(embeddedBatch);

            log.debug("임베딩 진행: {}/{} 청크", end, chunks.size());
        }

        return result;
    }

    private List<ReviewChunk> embedBatch(List<ReviewChunk> chunks) {
        // 텍스트만 추출
        List<String> texts = chunks.stream()
                .map(ReviewChunk::getText)
                .toList();

        // 배치 임베딩 API 호출
        List<float[]> vectors = embeddingPort.embedBatch(texts);

        // 벡터를 청크에 추가
        List<ReviewChunk> result = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            ReviewChunk original = chunks.get(i);
            ReviewChunk embedded = ReviewChunk.builder()
                    .chunkId(original.getChunkId())
                    .reviewId(original.getReviewId())
                    .chunkIndex(original.getChunkIndex())
                    .text(original.getText())
                    .vector(vectors.get(i))  // 벡터 추가
                    .sourceType(original.getSourceType())
                    .productId(original.getProductId())
                    .build();
            result.add(embedded);
        }

        return result;
    }
}