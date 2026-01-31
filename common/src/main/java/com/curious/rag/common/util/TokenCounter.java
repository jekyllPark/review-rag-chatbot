package com.curious.rag.common.util;

import org.springframework.stereotype.Component;

/**
 * 토큰 카운터 (간단한 추정)
 * TODO: tiktoken 또는 정확한 토큰 카운팅 라이브러리 사용
 */
@Component
public class TokenCounter {

    /**
     * 텍스트의 토큰 수 추정
     * @param text 텍스트
     * @return 토큰 수 (대략적)
     */
    public int count(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        // 간단한 추정: 4 characters ≈ 1 token (영어 기준)
        // 한글은 더 많은 토큰 소비 (개선 필요)
        return (int) Math.ceil(text.length() / 4.0);
    }

    /**
     * 여러 텍스트의 총 토큰 수
     */
    public int countAll(Iterable<String> texts) {
        int total = 0;
        for (String text : texts) {
            total += count(text);
        }
        return total;
    }
}