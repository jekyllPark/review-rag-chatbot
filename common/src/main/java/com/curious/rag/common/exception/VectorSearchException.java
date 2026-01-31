package com.curious.rag.common.exception;

/**
 * Vector Search 관련 예외
 */
public class VectorSearchException extends RagException {

    public VectorSearchException(String message) {
        super(message);
    }

    public VectorSearchException(String message, Throwable cause) {
        super(message, cause);
    }
}