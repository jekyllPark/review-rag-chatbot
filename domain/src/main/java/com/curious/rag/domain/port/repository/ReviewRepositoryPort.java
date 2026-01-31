package com.curious.rag.domain.port.repository;

import com.curious.rag.domain.model.Review;

import java.util.List;
import java.util.Optional;

/**
 * 리뷰 데이터 저장소 Port
 * 구현체: ReviewRepositoryAdapter (JPA 기반)
 */
public interface ReviewRepositoryPort {

    /**
     * 미임베딩 리뷰 조회 (배치에서 사용)
     * @return 임베딩 상태가 'pending' 또는 null인 리뷰 목록
     */
    List<Review> findAllUnembedded();

    /**
     * 임베딩 상태 업데이트
     * @param reviewId 리뷰 ID
     * @param status 상태 ("embedded", "failed" 등)
     */
    void updateEmbeddingStatus(String reviewId, String status);

    /**
     * ID로 리뷰 조회
     * @param reviewId 리뷰 ID
     * @return 리뷰 (Optional)
     */
    Optional<Review> findById(String reviewId);

    /**
     * 전체 리뷰 수 조회
     * @return 리뷰 개수
     */
    long count();
}