package com.curious.rag.domain.port.vectordb;

import com.curious.rag.domain.model.SearchResult;
import com.curious.rag.domain.model.ReviewChunk;

import java.util.List;

/**
 * Vector Database 검색/삽입 Port
 * 구현체: MilvusAdapter
 */
public interface VectorSearchPort {

    /**
     * 벡터 유사도 검색
     * @param queryVector 질문 벡터
     * @param topK 상위 K개 결과
     * @return 검색 결과 (score 내림차순 정렬)
     */
    List<SearchResult> search(float[] queryVector, int topK);

    /**
     * 벡터 배치 삽입 (임베딩 배치에서 사용)
     * @param chunks 삽입할 청크 목록 (벡터 + 메타데이터)
     */
    void insertBatch(List<ReviewChunk> chunks);

    /**
     * 컬렉션 존재 여부 확인
     * @param collectionName 컬렉션명
     * @return 존재 여부
     */
    boolean collectionExists(String collectionName);

    /**
     * 컬렉션 생성
     * @param collectionName 컬렉션명 (예: "text-embedding-3-small_v1")
     * @param dimension 벡터 차원
     */
    void createCollection(String collectionName, int dimension);

    /**
     * 컬렉션 삭제 (재임베딩 시 사용)
     * @param collectionName 컬렉션명
     */
    void dropCollection(String collectionName);
}
