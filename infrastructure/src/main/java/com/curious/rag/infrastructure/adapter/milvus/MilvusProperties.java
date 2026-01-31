package com.curious.rag.infrastructure.adapter.milvus;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "milvus")
public class MilvusProperties {

    /**
     * Milvus 호스트
     */
    private String host = "localhost";

    /**
     * Milvus 포트
     */
    private int port = 19530;

    /**
     * 컬렉션명 (embedding_model + version)
     */
    private String collectionName;

    /**
     * 거리 메트릭 (COSINE, L2, IP)
     */
    private String metricType = "COSINE";

    /**
     * 인덱스 타입 (IVF_FLAT, HNSW)
     */
    private String indexType = "IVF_FLAT";

    /**
     * IVF nlist 파라미터
     */
    private int nlist = 1024;
}