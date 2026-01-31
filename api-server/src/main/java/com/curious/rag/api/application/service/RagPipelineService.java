package com.curious.rag.api.application.service;

import com.curious.rag.api.config.RagProperties;
import com.curious.rag.api.interfaces.api.dto.ChatRequest;
import com.curious.rag.api.interfaces.api.dto.ChatResponse;
import com.curious.rag.domain.model.Context;
import com.curious.rag.domain.model.SearchResult;
import com.curious.rag.domain.port.embedding.EmbeddingPort;
import com.curious.rag.domain.port.llm.LlmPort;
import com.curious.rag.domain.port.llm.LlmRequest;
import com.curious.rag.domain.port.llm.LlmResponse;
import com.curious.rag.domain.port.vectordb.VectorSearchPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagPipelineService {

    private final EmbeddingPort embeddingPort;
    private final VectorSearchPort vectorSearchPort;
    private final LlmPort llmPort;

    private final ThresholdValidator thresholdValidator;
    private final ContextBuilder contextBuilder;
    private final ActionExtractor actionExtractor;
    private final PromptLoader promptLoader;
    private final QuestionClassifier questionClassifier;

    private final RagProperties ragProperties;

    /**
     * RAG 파이프라인 실행
     */
    public ChatResponse processQuestion(ChatRequest request) {
        String question = request.getMessage();
        log.info("질문 수신: {}", question);

        // Step 0: 질문 분류 (인사말/일반 대화 필터링)
        QuestionClassifier.QuestionType questionType = questionClassifier.classify(question);
        log.debug("질문 타입: {}", questionType);

        // 인사말이나 일반 대화인 경우 OUT_OF_SCOPE 처리
        if (questionType == QuestionClassifier.QuestionType.GREETING ||
            questionType == QuestionClassifier.QuestionType.GENERAL) {
            log.info("인사말/일반 대화 감지 → OUT_OF_SCOPE 처리");
            return handleOutOfScope(question);
        }

        // Step 1: 질문 임베딩
        float[] queryVector = embeddingPort.embed(question);
        log.debug("질문 임베딩 완료: {} 차원", queryVector.length);

        // Step 2: Vector Search
        int topK = ragProperties.getTopK();
        List<SearchResult> searchResults = vectorSearchPort.search(queryVector, topK);
        log.debug("검색 결과: {} 건", searchResults.size());

        // Step 3: Retrieval-gated 판단 (핵심)
        if (!thresholdValidator.isRelevant(searchResults)) {
            log.info("검색 결과 부족 → OUT_OF_SCOPE 처리");
            return handleOutOfScope(question);
        }

        // Step 4: Context 구성
        Context context = contextBuilder.buildContext(question, searchResults);
        log.debug("Context 구성 완료: {} 청크", context.getSearchResults().size());

        // Step 5: LLM 호출
        LlmResponse llmResponse = callLlm(context);
        log.debug("LLM 응답: {} 토큰", llmResponse.getTotalTokens());

        // Step 6: Action 생성/검증 (제품 관련 질문만 리다이렉트 포함)
        ChatResponse response = ChatResponse.builder()
                .message(llmResponse.getText())
                .actions(actionExtractor.extractActions(llmResponse, searchResults, questionType, question))
                .metadata(ChatResponse.MetadataDto.builder()
                        .searchResultCount(searchResults.size())
                        .maxScore(context.getMaxScore())
                        .model(llmResponse.getModel())
                        .totalTokens(llmResponse.getTotalTokens())
                        .build())
                .build();

        log.info("응답 생성 완료");
        return response;
    }

    /**
     * OUT_OF_SCOPE 처리 (검색 결과 부족)
     */
    private ChatResponse handleOutOfScope(String question) {
        String template = promptLoader.loadOutOfScopeTemplate();

        return ChatResponse.builder()
                .message(template)
                .actions(actionExtractor.getRecommendedActions())
                .build();
    }

    /**
     * LLM 호출
     */
    private LlmResponse callLlm(Context context) {
        String systemPrompt = promptLoader.loadSystemPrompt();

        LlmRequest request = LlmRequest.builder()
                .systemPrompt(systemPrompt)
                .userMessage(context.getQuestion())
                .contextChunks(context.getContextTexts())
                .temperature(ragProperties.getLlmTemperature())
                .maxTokens(ragProperties.getLlmMaxTokens())
                .build();

        return llmPort.generate(request);
    }
}