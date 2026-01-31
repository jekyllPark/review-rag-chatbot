package com.curious.rag.domain.port.llm;

/**
 * LLM 호출 Port (벤더 추상화)
 * 구현체: OpenAiLlmAdapter, GeminiLlmAdapter, DeepSeekLlmAdapter
 */
public interface LlmPort {

    /**
     * LLM 응답 생성
     * @param request LLM 요청 (system/user/context 포함)
     * @return LLM 응답
     */
    LlmResponse generate(LlmRequest request);

    /**
     * 사용 중인 LLM 모델명 반환
     * @return 모델명 (예: "gpt-4o-mini")
     */
    String getModelName();
}