package com.curious.rag.api.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Component
public class QuestionClassifier {

    // 인사말 패턴
    private static final List<String> GREETING_KEYWORDS = Arrays.asList(
            "안녕", "반갑", "하이", "헬로", "hello", "hi",
            "좋은 아침", "좋은 저녁", "처음 뵙", "만나서 반갑"
    );

    // 일반 대화 패턴 (리뷰와 무관)
    private static final List<String> GENERAL_KEYWORDS = Arrays.asList(
            "날씨", "시간", "오늘", "어제", "내일",
            "뭐해", "뭐 해", "어디", "누구",
            "이름", "너는", "당신"
    );

    /**
     * 인사말인지 판단
     */
    public boolean isGreeting(String question) {
        String normalizedQuestion = question.toLowerCase().trim();

        boolean isGreeting = GREETING_KEYWORDS.stream()
                .anyMatch(normalizedQuestion::contains);

        if (isGreeting) {
            log.debug("인사말 감지: {}", question);
        }

        return isGreeting;
    }

    /**
     * 일반 대화인지 판단 (리뷰와 무관)
     */
    public boolean isGeneralConversation(String question) {
        String normalizedQuestion = question.toLowerCase().trim();

        boolean isGeneral = GENERAL_KEYWORDS.stream()
                .anyMatch(normalizedQuestion::contains);

        if (isGeneral) {
            log.debug("일반 대화 감지: {}", question);
        }

        return isGeneral;
    }

    /**
     * 제품/리뷰 관련 질문인지 판단
     */
    public boolean isProductRelevant(String question) {
        String normalizedQuestion = question.toLowerCase().trim();

        // 제품/리뷰 관련 키워드
        List<String> productKeywords = Arrays.asList(
                "배송", "품질", "가격", "가성비", "리뷰",
                "상품", "제품", "사이즈", "색상", "디자인",
                "포장", "서비스", "추천", "좋", "나쁨",
                "만족", "불만", "후기", "평가"
        );

        boolean isRelevant = productKeywords.stream()
                .anyMatch(normalizedQuestion::contains);

        log.debug("제품 관련 질문 여부: {} (질문: {})", isRelevant, question);

        return isRelevant;
    }

    /**
     * 질문 타입 판단
     */
    public QuestionType classify(String question) {
        if (isGreeting(question)) {
            return QuestionType.GREETING;
        }

        if (isGeneralConversation(question)) {
            return QuestionType.GENERAL;
        }

        if (isProductRelevant(question)) {
            return QuestionType.PRODUCT_REVIEW;
        }

        return QuestionType.UNKNOWN;
    }

    public enum QuestionType {
        GREETING,           // 인사말
        GENERAL,            // 일반 대화
        PRODUCT_REVIEW,     // 제품/리뷰 관련
        UNKNOWN             // 불명확
    }
}
