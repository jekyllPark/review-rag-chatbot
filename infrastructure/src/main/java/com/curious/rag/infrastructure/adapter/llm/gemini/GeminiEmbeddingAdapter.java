package com.curious.rag.infrastructure.adapter.llm.gemini;

import com.curious.rag.common.exception.LlmException;
import com.curious.rag.domain.port.embedding.EmbeddingPort;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "llm", name = "provider", havingValue = "gemini")
public class GeminiEmbeddingAdapter implements EmbeddingPort {

    private final GeminiProperties properties;

    @Override
    public float[] embed(String text) {
        List<float[]> results = embedBatch(List.of(text));
        return results.get(0);
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        try {
            log.debug("Gemini API Key: {} (length: {})",
                    properties.getApiKey() != null ? "***" + properties.getApiKey().substring(Math.max(0, properties.getApiKey().length() - 4)) : "null",
                    properties.getApiKey() != null ? properties.getApiKey().length() : 0);

            WebClient webClient = WebClient.builder()
                    .baseUrl(properties.getBaseUrl())
                    .defaultHeader("Content-Type", "application/json")
                    .build();

            List<float[]> vectors = new ArrayList<>();

            // Gemini API는 배치 임베딩을 지원하지 않으므로 개별 호출
            for (String text : texts) {
                EmbeddingRequest request = new EmbeddingRequest();
                request.content = new Content();
                request.content.parts = List.of(new Part(text));

                String url = String.format("/v1beta/models/%s:embedContent?key=%s",
                        properties.getEmbeddingModel(),
                        properties.getApiKey());

                EmbeddingResponse response = webClient.post()
                        .uri(url)
                        .body(Mono.just(request), EmbeddingRequest.class)
                        .retrieve()
                        .bodyToMono(EmbeddingResponse.class)
                        .timeout(Duration.ofSeconds(properties.getTimeout()))
                        .block();

                if (response != null && response.embedding != null && response.embedding.values != null) {
                    float[] vector = new float[response.embedding.values.size()];
                    for (int i = 0; i < response.embedding.values.size(); i++) {
                        vector[i] = response.embedding.values.get(i).floatValue();
                    }
                    vectors.add(vector);
                } else {
                    throw new LlmException("Gemini API 응답이 비어있습니다");
                }
            }

            log.debug("임베딩 완료: {} 텍스트 → {} 차원", texts.size(), getDimension());
            return vectors;

        } catch (Exception e) {
            log.error("Gemini 임베딩 실패", e);
            throw new LlmException("Gemini 임베딩 중 오류 발생", e);
        }
    }

    @Override
    public String getModelName() {
        return properties.getEmbeddingModel();
    }

    @Override
    public int getDimension() {
        // text-embedding-004: 768 dimensions
        return 768;
    }

    // Request/Response DTOs
    @Data
    static class EmbeddingRequest {
        private Content content;
    }

    @Data
    static class Content {
        private List<Part> parts;
    }

    @Data
    static class Part {
        private String text;

        public Part(String text) {
            this.text = text;
        }
    }

    @Data
    static class EmbeddingResponse {
        private Embedding embedding;
    }

    @Data
    static class Embedding {
        private List<Double> values;
    }
}
