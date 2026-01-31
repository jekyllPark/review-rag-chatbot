package com.curious.rag.infrastructure.adapter.milvus;

import com.curious.rag.common.exception.VectorSearchException;
import com.curious.rag.domain.model.ReviewChunk;
import com.curious.rag.domain.model.SearchResult;
import com.curious.rag.domain.port.vectordb.VectorSearchPort;
import io.milvus.client.MilvusServiceClient;
import io.milvus.grpc.DataType;
import io.milvus.grpc.MutationResult;
import io.milvus.grpc.SearchResults;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import io.milvus.param.R;
import io.milvus.param.RpcStatus;
import io.milvus.param.collection.*;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.param.index.CreateIndexParam;
import io.milvus.response.SearchResultsWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class MilvusAdapter implements VectorSearchPort {

    private final MilvusClientWrapper clientWrapper;
    private final MilvusProperties properties;

    @Override
    public List<SearchResult> search(float[] queryVector, int topK) {
        String collectionName = properties.getCollectionName();

        try {
            MilvusServiceClient client = clientWrapper.getClient();

            // 컬렉션 로드 (메모리에 로드되어야 검색 가능)
            ensureCollectionLoaded(collectionName);

            // float[] → List<Float> 변환
            List<Float> vectorList = new ArrayList<>(queryVector.length);
            for (float v : queryVector) {
                vectorList.add(v);
            }

            // 검색 파라미터 구성
            SearchParam searchParam = SearchParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withMetricType(MetricType.valueOf(properties.getMetricType()))
                    .withVectorFieldName("vector")
                    .withVectors(Collections.singletonList(vectorList))
                    .withTopK(topK)
                    .withOutFields(Arrays.asList(
                            "review_id", "chunk_text", "chunk_index",
                            "product_id", "source_type"
                    ))
                    .build();

            R<SearchResults> response = client.search(searchParam);

            if (response.getStatus() != R.Status.Success.getCode()) {
                throw new VectorSearchException("Milvus 검색 실패: " + response.getMessage());
            }

            // 결과 파싱
            return parseSearchResults(response.getData());

        } catch (Exception e) {
            log.error("Milvus 검색 중 오류 발생", e);
            throw new VectorSearchException("벡터 검색 실패", e);
        }
    }

    @Override
    public void insertBatch(List<ReviewChunk> chunks) {
        if (chunks.isEmpty()) {
            return;
        }

        String collectionName = properties.getCollectionName();

        try {
            MilvusServiceClient client = clientWrapper.getClient();

            // 컬렉션이 없으면 자동 생성
            if (!collectionExists(collectionName)) {
                int dimension = chunks.get(0).getVector().length;
                log.info("Milvus 컬렉션 '{}' 생성 중 (dimension: {})", collectionName, dimension);
                createCollection(collectionName, dimension);
            }

            // 데이터 준비
            List<String> chunkIds = new ArrayList<>();
            List<String> reviewIds = new ArrayList<>();
            List<String> chunkTexts = new ArrayList<>();
            List<Integer> chunkIndexes = new ArrayList<>();
            List<String> productIds = new ArrayList<>();
            List<String> sourceTypes = new ArrayList<>();
            List<List<Float>> vectors = new ArrayList<>();

            for (ReviewChunk chunk : chunks) {
                chunkIds.add(chunk.getChunkId());
                reviewIds.add(chunk.getReviewId());
                chunkTexts.add(chunk.getText());
                chunkIndexes.add(chunk.getChunkIndex());
                productIds.add(chunk.getProductId());
                sourceTypes.add(chunk.getSourceType());

                // float[] → List<Float> 변환
                List<Float> vectorList = new ArrayList<>();
                for (float v : chunk.getVector()) {
                    vectorList.add(v);
                }
                vectors.add(vectorList);
            }

            // 필드 데이터 구성
            List<InsertParam.Field> fields = Arrays.asList(
                    new InsertParam.Field("chunk_id", chunkIds),
                    new InsertParam.Field("review_id", reviewIds),
                    new InsertParam.Field("chunk_text", chunkTexts),
                    new InsertParam.Field("chunk_index", chunkIndexes),
                    new InsertParam.Field("product_id", productIds),
                    new InsertParam.Field("source_type", sourceTypes),
                    new InsertParam.Field("vector", vectors)
            );

            InsertParam insertParam = InsertParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withFields(fields)
                    .build();

            R<MutationResult> response = client.insert(insertParam);

            if (response.getStatus() != R.Status.Success.getCode()) {
                throw new VectorSearchException("Milvus 삽입 실패: " + response.getMessage());
            }

            // Flush (데이터 영속화)
            client.flush(FlushParam.newBuilder()
                    .withCollectionNames(Collections.singletonList(collectionName))
                    .build());

            log.debug("Milvus 삽입 완료: {} 청크", chunks.size());

        } catch (Exception e) {
            log.error("Milvus 삽입 중 오류 발생", e);
            throw new VectorSearchException("벡터 삽입 실패", e);
        }
    }

    @Override
    public boolean collectionExists(String collectionName) {
        try {
            MilvusServiceClient client = clientWrapper.getClient();
            R<Boolean> response = client.hasCollection(HasCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .build());

            return response.getData() != null && response.getData();

        } catch (Exception e) {
            log.error("컬렉션 존재 확인 실패", e);
            return false;
        }
    }

    @Override
    public void createCollection(String collectionName, int dimension) {
        try {
            MilvusServiceClient client = clientWrapper.getClient();

            // 스키마 정의
            FieldType chunkIdField = FieldType.newBuilder()
                    .withName("chunk_id")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(64)
                    .withPrimaryKey(true)
                    .build();

            FieldType reviewIdField = FieldType.newBuilder()
                    .withName("review_id")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(64)
                    .build();

            FieldType chunkTextField = FieldType.newBuilder()
                    .withName("chunk_text")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(2000)
                    .build();

            FieldType chunkIndexField = FieldType.newBuilder()
                    .withName("chunk_index")
                    .withDataType(DataType.Int32)
                    .build();

            FieldType productIdField = FieldType.newBuilder()
                    .withName("product_id")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(64)
                    .build();

            FieldType sourceTypeField = FieldType.newBuilder()
                    .withName("source_type")
                    .withDataType(DataType.VarChar)
                    .withMaxLength(32)
                    .build();

            FieldType vectorField = FieldType.newBuilder()
                    .withName("vector")
                    .withDataType(DataType.FloatVector)
                    .withDimension(dimension)
                    .build();

            CreateCollectionParam createParam = CreateCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .withDescription("리뷰 임베딩 벡터 컬렉션")
                    .withFieldTypes(Arrays.asList(
                            chunkIdField, reviewIdField, chunkTextField,
                            chunkIndexField, productIdField, sourceTypeField,
                            vectorField
                    ))
                    .build();

            R<RpcStatus> response = client.createCollection(createParam);

            if (response.getStatus() != R.Status.Success.getCode()) {
                throw new VectorSearchException("컬렉션 생성 실패: " + response.getMessage());
            }

            // 인덱스 생성 (검색 성능 향상)
            createIndex(collectionName);

            log.info("Milvus 컬렉션 생성 완료: {} (dim={})", collectionName, dimension);

        } catch (Exception e) {
            log.error("컬렉션 생성 중 오류 발생", e);
            throw new VectorSearchException("컬렉션 생성 실패", e);
        }
    }

    @Override
    public void dropCollection(String collectionName) {
        try {
            MilvusServiceClient client = clientWrapper.getClient();

            R<RpcStatus> response = client.dropCollection(DropCollectionParam.newBuilder()
                    .withCollectionName(collectionName)
                    .build());

            if (response.getStatus() != R.Status.Success.getCode()) {
                throw new VectorSearchException("컬렉션 삭제 실패: " + response.getMessage());
            }

            log.info("Milvus 컬렉션 삭제 완료: {}", collectionName);

        } catch (Exception e) {
            log.error("컬렉션 삭제 중 오류 발생", e);
            throw new VectorSearchException("컬렉션 삭제 실패", e);
        }
    }

    // ========== Private Methods ==========

    private void createIndex(String collectionName) {
        MilvusServiceClient client = clientWrapper.getClient();

        CreateIndexParam indexParam = CreateIndexParam.newBuilder()
                .withCollectionName(collectionName)
                .withFieldName("vector")
                .withIndexType(IndexType.IVF_FLAT)
                .withMetricType(MetricType.COSINE)
                .withExtraParam("{\"nlist\":" + properties.getNlist() + "}")
                .build();

        client.createIndex(indexParam);
    }

    private void ensureCollectionLoaded(String collectionName) {
        MilvusServiceClient client = clientWrapper.getClient();

        // 로드 상태 확인 (간단하게 항상 로드 시도)
        client.loadCollection(LoadCollectionParam.newBuilder()
                .withCollectionName(collectionName)
                .build());
    }

    private List<SearchResult> parseSearchResults(SearchResults searchResults) {
        SearchResultsWrapper wrapper = new SearchResultsWrapper(searchResults.getResults());
        List<SearchResult> results = new ArrayList<>();

        List<SearchResultsWrapper.IDScore> idScores = wrapper.getIDScore(0);
        for (int i = 0; i < idScores.size(); i++) {
            SearchResultsWrapper.IDScore idScore = idScores.get(i);

            String reviewId = (String) wrapper.getFieldData("review_id", 0).get(i);
            String chunkText = (String) wrapper.getFieldData("chunk_text", 0).get(i);
            Integer chunkIndex = (Integer) wrapper.getFieldData("chunk_index", 0).get(i);
            String productId = (String) wrapper.getFieldData("product_id", 0).get(i);
            String sourceType = (String) wrapper.getFieldData("source_type", 0).get(i);

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("product_id", productId);
            metadata.put("source_type", sourceType);

            SearchResult result = SearchResult.builder()
                    .documentId(reviewId)
                    .chunkText(chunkText)
                    .score((float) idScore.getScore())
                    .chunkIndex(chunkIndex)
                    .metadata(metadata)
                    .build();

            results.add(result);
        }

        return results;
    }
}
