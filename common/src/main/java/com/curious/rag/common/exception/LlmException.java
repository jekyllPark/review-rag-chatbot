package com.curious.rag.common.exception;

/**
 * LLM 호출 관련 예외
 */
public class LlmException extends RagException {

    public LlmException(String message) {
        super(message);
    }

    public LlmException(String message, Throwable cause) {
        super(message, cause);
    }
}