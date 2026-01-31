package com.curious.rag.domain.port.embedding;

import java.util.List;

/**
 * 텍스트를 벡터로 변환하는 Port
 * 구현체: OpenAiEmbeddingAdapter
 */
public interface EmbeddingPort {

    /**
     * 단일 텍스트를 임베딩
     * @param text 임베딩할 텍스트
     * @return 벡터 (예: 1536차원 float 배열)
     */
    float[] embed(String text);

    /**
     * 여러 텍스트를 배치로 임베딩 (비용/성능 최적화)
     * @param texts 임베딩할 텍스트 목록
     * @return 벡터 목록
     */
    List<float[]> embedBatch(List<String> texts);

    /**
     * 사용 중인 임베딩 모델명 반환
     * @return 모델명 (예: "text-embedding-3-small")
     */
    String getModelName();

    /**
     * 벡터 차원 수 반환
     * @return 차원 (예: 1536)
     */
    int getDimension();
}
