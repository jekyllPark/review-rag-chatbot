package com.curious.rag.infrastructure.adapter.llm.openai;

import com.curious.rag.common.exception.LlmException;
import com.curious.rag.domain.port.embedding.EmbeddingPort;
import com.theokanning.openai.embedding.EmbeddingRequest;
import com.theokanning.openai.embedding.EmbeddingResult;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "llm", name = "provider", havingValue = "openai", matchIfMissing = true)
public class OpenAiEmbeddingAdapter implements EmbeddingPort {

    private final OpenAiProperties properties;

    @Override
    public float[] embed(String text) {
        List<float[]> results = embedBatch(List.of(text));
        return results.get(0);
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        try {
            OpenAiService service = new OpenAiService(
                    properties.getApiKey(),
                    Duration.ofSeconds(properties.getTimeout())
            );

            EmbeddingRequest embeddingRequest = EmbeddingRequest.builder()
                    .model(properties.getEmbeddingModel())
                    .input(texts)
                    .build();

            EmbeddingResult result = service.createEmbeddings(embeddingRequest);

            List<float[]> vectors = new ArrayList<>();
            for (int i = 0; i < result.getData().size(); i++) {
                List<Double> embedding = result.getData().get(i).getEmbedding();
                float[] vector = new float[embedding.size()];

                for (int j = 0; j < embedding.size(); j++) {
                    vector[j] = embedding.get(j).floatValue();
                }

                vectors.add(vector);
            }

            log.debug("임베딩 완료: {} 텍스트 → {} 차원", texts.size(), getDimension());
            return vectors;

        } catch (Exception e) {
            log.error("OpenAI 임베딩 실패", e);
            throw new LlmException("OpenAI 임베딩 중 오류 발생", e);
        }
    }

    @Override
    public String getModelName() {
        return properties.getEmbeddingModel();
    }

    @Override
    public int getDimension() {
        // text-embedding-3-small: 1536
        // text-embedding-3-large: 3072
        String model = properties.getEmbeddingModel();
        if (model.contains("large")) {
            return 3072;
        }
        return 1536;
    }
}