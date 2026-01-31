package com.curious.rag.infrastructure.adapter.llm.gemini;

import com.curious.rag.common.exception.LlmException;
import com.curious.rag.domain.port.llm.LlmPort;
import com.curious.rag.domain.port.llm.LlmRequest;
import com.curious.rag.domain.port.llm.LlmResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "llm", name = "provider", havingValue = "gemini")
public class GeminiLlmAdapter implements LlmPort {

    private final GeminiProperties properties;

    @Override
    public LlmResponse generate(LlmRequest request) {
        try {
            WebClient webClient = WebClient.builder()
                    .baseUrl(properties.getBaseUrl())
                    .defaultHeader("Content-Type", "application/json")
                    .build();

            // Request 구성
            GenerateContentRequest geminiRequest = new GenerateContentRequest();

            // System Instruction
            if (request.getSystemPrompt() != null && !request.getSystemPrompt().isEmpty()) {
                geminiRequest.systemInstruction = new SystemInstruction();
                geminiRequest.systemInstruction.parts = List.of(new Part(request.getSystemPrompt()));
            }

            // User Message (Context 포함)
            String fullPrompt = request.buildFullPrompt();
            Content content = new Content();
            content.role = "user";
            content.parts = List.of(new Part(fullPrompt));
            geminiRequest.contents = List.of(content);

            // Generation Config
            geminiRequest.generationConfig = new GenerationConfig();
            geminiRequest.generationConfig.temperature = (double) request.getTemperature();
            geminiRequest.generationConfig.maxOutputTokens = request.getMaxTokens();

            String url = String.format("/v1beta/models/%s:generateContent?key=%s",
                    properties.getChatModel(),
                    properties.getApiKey());

            GenerateContentResponse response = webClient.post()
                    .uri(url)
                    .body(Mono.just(geminiRequest), GenerateContentRequest.class)
                    .retrieve()
                    .bodyToMono(GenerateContentResponse.class)
                    .timeout(Duration.ofSeconds(properties.getTimeout()))
                    .block();

            if (response == null || response.candidates == null || response.candidates.isEmpty()) {
                throw new LlmException("Gemini API 응답이 비어있습니다");
            }

            String responseText = response.candidates.get(0).content.parts.get(0).text;

            int promptTokens = 0;
            int completionTokens = 0;
            if (response.usageMetadata != null) {
                promptTokens = response.usageMetadata.promptTokenCount;
                completionTokens = response.usageMetadata.candidatesTokenCount;
            }

            return LlmResponse.builder()
                    .text(responseText)
                    .promptTokens(promptTokens)
                    .completionTokens(completionTokens)
                    .model(properties.getChatModel())
                    .build();

        } catch (Exception e) {
            log.error("Gemini LLM 호출 실패", e);
            throw new LlmException("Gemini LLM 호출 중 오류 발생", e);
        }
    }

    @Override
    public String getModelName() {
        return properties.getChatModel();
    }

    // Request/Response DTOs
    @Data
    static class GenerateContentRequest {
        private SystemInstruction systemInstruction;
        private List<Content> contents;
        private GenerationConfig generationConfig;
    }

    @Data
    static class SystemInstruction {
        private List<Part> parts;
    }

    @Data
    static class Content {
        private String role;
        private List<Part> parts;
    }

    @Data
    static class Part {
        private String text;

        public Part() {}

        public Part(String text) {
            this.text = text;
        }
    }

    @Data
    static class GenerationConfig {
        private Double temperature;
        private Integer maxOutputTokens;
    }

    @Data
    static class GenerateContentResponse {
        private List<Candidate> candidates;
        private UsageMetadata usageMetadata;
    }

    @Data
    static class Candidate {
        private Content content;
    }

    @Data
    static class UsageMetadata {
        private int promptTokenCount;
        private int candidatesTokenCount;
        private int totalTokenCount;
    }
}
