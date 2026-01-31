package com.curious.rag.api.interfaces.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * 사용자 질문
     */
    @NotBlank(message = "메시지는 필수입니다")
    @Size(min = 1, max = 500, message = "메시지는 1~500자 이내여야 합니다")
    private String message;
}