package com.curious.rag.infrastructure.adapter.mysql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 리뷰 JPA Repository
 */
@Repository
public interface ReviewJpaRepository extends JpaRepository<ReviewEntity, String> {

    /**
     * 미임베딩 리뷰 조회
     */
    @Query("SELECT r FROM ReviewEntity r WHERE r.embeddingStatus IS NULL OR r.embeddingStatus = 'pending' OR r.embeddingStatus = 'failed'")
    List<ReviewEntity> findAllUnembedded();
}