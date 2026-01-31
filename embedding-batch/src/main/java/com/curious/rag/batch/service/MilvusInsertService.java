package com.curious.rag.batch.service;

import com.curious.rag.batch.config.BatchProperties;
import com.curious.rag.domain.model.ReviewChunk;
import com.curious.rag.domain.port.embedding.EmbeddingPort;
import com.curious.rag.domain.port.vectordb.VectorSearchPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MilvusInsertService {

    private final VectorSearchPort vectorSearchPort;
    private final EmbeddingPort embeddingPort;
    private final BatchProperties batchProperties;

    /**
     * Milvus에 청크 벡터 삽입
     */
    public void insertChunks(List<ReviewChunk> chunks) {
        if (chunks.isEmpty()) {
            return;
        }

        // 컬렉션 존재 확인 및 생성
        String collectionName = buildCollectionName();
        ensureCollectionExists(collectionName);

        // Bulk Insert
        vectorSearchPort.insertBatch(chunks);

        log.debug("Milvus 삽입 완료: {} 청크 → {}", chunks.size(), collectionName);
    }

    private void ensureCollectionExists(String collectionName) {
        if (!vectorSearchPort.collectionExists(collectionName)) {
            int dimension = embeddingPort.getDimension();
            vectorSearchPort.createCollection(collectionName, dimension);
            log.info("Milvus 컬렉션 생성: {} (dim={})", collectionName, dimension);
        }
    }

    private String buildCollectionName() {
        String model = embeddingPort.getModelName();
        String version = batchProperties.getEmbeddingVersion();  // "v1"
        return model.replace("-", "_") + "_" + version;
        // 예: "text_embedding_3_small_v1"
    }
}