package com.curious.rag.common.exception;

/**
 * RAG 시스템 공통 예외
 */
public class RagException extends RuntimeException {

    public RagException(String message) {
        super(message);
    }

    public RagException(String message, Throwable cause) {
        super(message, cause);
    }
}
