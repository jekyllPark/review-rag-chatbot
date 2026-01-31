package com.curious.rag.api.interfaces.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatResponse {

    /**
     * 봇 응답 메시지
     */
    private String message;

    /**
     * 액션 버튼 목록 (선택적)
     */
    private List<ActionDto> actions;

    /**
     * 메타데이터 (디버깅용, 선택적)
     */
    private MetadataDto metadata;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetadataDto {
        /**
         * 검색 결과 수
         */
        private Integer searchResultCount;

        /**
         * 최고 유사도 점수
         */
        private Float maxScore;

        /**
         * LLM 모델명
         */
        private String model;

        /**
         * 토큰 사용량
         */
        private Integer totalTokens;
    }
}