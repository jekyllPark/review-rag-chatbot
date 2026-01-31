package com.curious.rag.domain.port.llm;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * LLM 요청
 */
@Getter
@Builder
public class LlmRequest {
    private final String systemPrompt;      // System 역할 프롬프트
    private final String userMessage;       // 사용자 질문
    private final List<String> contextChunks;  // RAG Context (검색된 청크들)

    @Builder.Default
    private final float temperature = 0.7f;

    @Builder.Default
    private final int maxTokens = 500;

    /**
     * Context를 포함한 전체 프롬프트 생성
     */
    public String buildFullPrompt() {
        StringBuilder sb = new StringBuilder();

        if (contextChunks != null && !contextChunks.isEmpty()) {
            sb.append("=== 참고 리뷰 데이터 ===\n");
            for (int i = 0; i < contextChunks.size(); i++) {
                sb.append(String.format("[%d] %s\n", i + 1, contextChunks.get(i)));
            }
            sb.append("\n");
        }

        sb.append("=== 질문 ===\n");
        sb.append(userMessage);

        return sb.toString();
    }
}
