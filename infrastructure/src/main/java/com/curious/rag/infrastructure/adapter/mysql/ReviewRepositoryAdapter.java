package com.curious.rag.infrastructure.adapter.mysql;

import com.curious.rag.domain.model.Review;
import com.curious.rag.domain.port.repository.ReviewRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ReviewRepositoryPort 구현체 (JPA 기반)
 */
@Component
@RequiredArgsConstructor
public class ReviewRepositoryAdapter implements ReviewRepositoryPort {

    private final ReviewJpaRepository jpaRepository;

    @Override
    public List<Review> findAllUnembedded() {
        return jpaRepository.findAllUnembedded().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateEmbeddingStatus(String reviewId, String status) {
        jpaRepository.findById(reviewId).ifPresent(entity -> {
            entity.updateEmbeddingStatus(status);
            jpaRepository.save(entity);
        });
    }

    @Override
    public Optional<Review> findById(String reviewId) {
        return jpaRepository.findById(reviewId)
                .map(this::toDomain);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    // Entity → Domain 변환
    private Review toDomain(ReviewEntity entity) {
        return Review.builder()
                .reviewId(entity.getReviewId())
                .productId(entity.getProductId())
                .userId(entity.getUserId())
                .rating(entity.getRating())
                .reviewText(entity.getReviewText())
                .createdAt(entity.getCreatedAt())
                .embeddingStatus(entity.getEmbeddingStatus())
                .embeddingModel(entity.getEmbeddingModel())
                .embeddingVersion(entity.getEmbeddingVersion())
                .lastEmbeddedAt(entity.getLastEmbeddedAt())
                .build();
    }
}