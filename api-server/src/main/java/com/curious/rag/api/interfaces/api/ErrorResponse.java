package com.curious.rag.api.interfaces.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * 에러 코드
     */
    private String code;

    /**
     * 에러 메시지
     */
    private String message;

    /**
     * 상세 정보 (선택적)
     */
    private Map<String, String> details;

    /**
     * 타임스탬프
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}