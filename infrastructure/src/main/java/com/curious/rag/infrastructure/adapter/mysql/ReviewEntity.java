package com.curious.rag.infrastructure.adapter.mysql;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 리뷰 JPA Entity
 */
@Entity
@Table(name = "reviews")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ReviewEntity {

    @Id
    @Column(name = "review_id", length = 64)
    private String reviewId;

    @Column(name = "product_id", length = 64, nullable = false)
    private String productId;

    @Column(name = "user_id", length = 64, nullable = false)
    private String userId;

    @Column(name = "rating", nullable = false)
    private int rating;

    @Column(name = "review_text", columnDefinition = "TEXT", nullable = false)
    private String reviewText;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 임베딩 관련 필드
    @Column(name = "embedding_status", length = 32)
    private String embeddingStatus;

    @Column(name = "embedding_model", length = 64)
    private String embeddingModel;

    @Column(name = "embedding_version", length = 32)
    private String embeddingVersion;

    @Column(name = "last_embedded_at")
    private LocalDateTime lastEmbeddedAt;

    public void updateEmbeddingStatus(String status) {
        this.embeddingStatus = status;
        if ("embedded".equals(status)) {
            this.lastEmbeddedAt = LocalDateTime.now();
        }
    }
}