package com.curious.rag.batch.runner;

import com.curious.rag.batch.service.ChunkingService;
import com.curious.rag.batch.service.EmbeddingService;
import com.curious.rag.batch.service.MilvusInsertService;
import com.curious.rag.domain.model.Review;
import com.curious.rag.domain.model.ReviewChunk;
import com.curious.rag.domain.port.repository.ReviewRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmbeddingBatchRunner implements CommandLineRunner {

    private final ReviewRepositoryPort reviewRepository;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final MilvusInsertService milvusInsertService;

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Embedding Batch 시작 ===");

        // 1. 미임베딩 리뷰 조회
        List<Review> unembeddedReviews = reviewRepository.findAllUnembedded();
        log.info("미임베딩 리뷰 수: {}", unembeddedReviews.size());

        if (unembeddedReviews.isEmpty()) {
            log.info("임베딩할 리뷰가 없습니다.");
            return;
        }

        // 2. 배치 처리
        int totalProcessed = 0;
        int totalFailed = 0;

        for (Review review : unembeddedReviews) {
            try {
                processReview(review);
                totalProcessed++;

                if (totalProcessed % 100 == 0) {
                    log.info("진행 중... {}/{}", totalProcessed, unembeddedReviews.size());
                }
            } catch (Exception e) {
                log.error("리뷰 처리 실패: reviewId={}", review.getReviewId(), e);
                reviewRepository.updateEmbeddingStatus(review.getReviewId(), "failed");
                totalFailed++;
            }
        }

        // 3. 통계 출력
        log.info("=== Embedding Batch 완료 ===");
        log.info("성공: {}, 실패: {}, 전체: {}",
                totalProcessed, totalFailed, unembeddedReviews.size());
    }

    private void processReview(Review review) {
        // 1) Chunking
        List<ReviewChunk> chunks = chunkingService.chunk(review);

        // 2) Embedding
        List<ReviewChunk> embeddedChunks = embeddingService.embedChunks(chunks);

        // 3) Milvus Insert
        milvusInsertService.insertChunks(embeddedChunks);

        // 4) 상태 업데이트
        reviewRepository.updateEmbeddingStatus(review.getReviewId(), "embedded");
    }
}