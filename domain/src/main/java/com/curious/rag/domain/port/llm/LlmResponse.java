package com.curious.rag.domain.port.llm;

import lombok.Builder;
import lombok.Getter;

/**
 * LLM 응답
 */
@Getter
@Builder
public class LlmResponse {
    private final String text;              // 생성된 응답 텍스트
    private final int promptTokens;         // 입력 토큰 수
    private final int completionTokens;     // 출력 토큰 수
    private final String model;             // 사용된 모델명

    public int getTotalTokens() {
        return promptTokens + completionTokens;
    }
}
