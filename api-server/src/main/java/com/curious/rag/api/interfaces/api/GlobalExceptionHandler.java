package com.curious.rag.api.interfaces.api;

import com.curious.rag.common.exception.LlmException;
import com.curious.rag.common.exception.RagException;
import com.curious.rag.common.exception.VectorSearchException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Validation 오류 처리
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse response = ErrorResponse.builder()
                .code("VALIDATION_ERROR")
                .message("입력값 검증 실패")
                .details(errors)
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * LLM 예외 처리
     */
    @ExceptionHandler(LlmException.class)
    public ResponseEntity<ErrorResponse> handleLlmException(LlmException ex) {
        log.error("LLM 오류 발생", ex);

        ErrorResponse response = ErrorResponse.builder()
                .code("LLM_ERROR")
                .message("LLM 호출 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.")
                .build();

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }

    /**
     * Vector Search 예외 처리
     */
    @ExceptionHandler(VectorSearchException.class)
    public ResponseEntity<ErrorResponse> handleVectorSearchException(
            VectorSearchException ex) {
        log.error("Vector Search 오류 발생", ex);

        ErrorResponse response = ErrorResponse.builder()
                .code("VECTOR_SEARCH_ERROR")
                .message("검색 중 오류가 발생했습니다.")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * RAG 일반 예외 처리
     */
    @ExceptionHandler(RagException.class)
    public ResponseEntity<ErrorResponse> handleRagException(RagException ex) {
        log.error("RAG 오류 발생", ex);

        ErrorResponse response = ErrorResponse.builder()
                .code("RAG_ERROR")
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * 기타 예외 처리
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error("예상치 못한 오류 발생", ex);

        ErrorResponse response = ErrorResponse.builder()
                .code("INTERNAL_ERROR")
                .message("서버 오류가 발생했습니다.")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
