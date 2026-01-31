package com.curious.rag.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 채팅 메시지
 */
@Getter
@Builder
public class ChatMessage {
    private final String messageId;
    private final String userMessage;       // 사용자 질문
    private final String assistantMessage;  // 봇 응답
    private final List<Action> actions;     // 액션 버튼
    private final LocalDateTime timestamp;

    @Getter
    @Builder
    public static class Action {
        private final String type;          // "redirect", "link", "action"
        private final String label;         // 버튼 텍스트
        private final String url;           // redirect/link URL
        private final String payload;       // action 페이로드 (JSON)
    }
}