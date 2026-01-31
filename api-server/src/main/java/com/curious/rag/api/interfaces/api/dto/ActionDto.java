package com.curious.rag.api.interfaces.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionDto {

    /**
     * 액션 타입
     * - redirect: 페이지 이동
     * - link: 외부 링크 열기
     * - question: 추천 질문
     * - action: 커스텀 액션
     */
    private String type;

    /**
     * 버튼 표시 텍스트
     */
    private String label;

    /**
     * 액션 페이로드 (JSON string)
     */
    private String payload;
}