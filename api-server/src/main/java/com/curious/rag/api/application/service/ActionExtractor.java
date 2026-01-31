package com.curious.rag.api.application.service;

import com.curious.rag.api.interfaces.api.dto.ActionDto;
import com.curious.rag.domain.model.SearchResult;
import com.curious.rag.domain.port.llm.LlmResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActionExtractor {

    // 특정 ID 패턴 (review-XXXXXX, product-XXXXXX)
    private static final Pattern SPECIFIC_ID_PATTERN = Pattern.compile(
            "(review-\\d+|product-\\d+|review-[a-zA-Z0-9]+|product-[a-zA-Z0-9]+)",
            Pattern.CASE_INSENSITIVE
    );

    // 최소 점수 threshold (이 점수 이상만 리다이렉트 제공)
    private static final float MIN_SCORE_FOR_REDIRECT = 0.7f;

    /**
     * 검색 결과 기반으로 Action 생성
     * 서버에서 Rule 기반으로 생성 (LLM이 임의 JSON 생성 안 함)
     * 제품 관련 질문일 때만 리다이렉트 액션 포함
     */
    public List<ActionDto> extractActions(LlmResponse llmResponse,
                                          List<SearchResult> searchResults,
                                          QuestionClassifier.QuestionType questionType,
                                          String originalQuestion) {
        List<ActionDto> actions = new ArrayList<>();

        // 특정 리뷰/상품 ID를 언급한 경우 리다이렉트 제공하지 않음
        if (hasSpecificIdMention(originalQuestion)) {
            log.debug("특정 ID 언급 감지 - 리다이렉트 제공 안 함: {}", originalQuestion);
            return actions;
        }

        // 제품 리뷰 관련 질문일 때만 리다이렉트 제공
        if (questionType == QuestionClassifier.QuestionType.PRODUCT_REVIEW) {
            // 검색 결과를 점수 기준으로 필터링 및 정렬
            List<SearchResult> relevantResults = searchResults.stream()
                    .filter(result -> result.getScore() >= MIN_SCORE_FOR_REDIRECT)
                    .sorted((a, b) -> Float.compare(b.getScore(), a.getScore()))
                    .collect(Collectors.toList());

            // 관련성 높은 제품만 추출 (점수 기반으로 1~3개 유동적)
            Set<String> productIds = relevantResults.stream()
                    .map(result -> (String) result.getMetadata().get("product_id"))
                    .filter(id -> id != null)
                    .distinct()
                    .limit(determineProductLimit(relevantResults))  // 유동적 개수
                    .collect(Collectors.toSet());

            // 제품 상세 보기 액션 생성
            for (String productId : productIds) {
                actions.add(ActionDto.builder()
                        .type("redirect")
                        .label("상품 " + productId + " 보기")
                        .payload(buildPayload("url", "/products/" + productId))
                        .build());
            }
        }

        log.debug("생성된 액션: {} 개 (질문 타입: {})", actions.size(), questionType);
        return actions;
    }

    /**
     * 특정 ID 언급 여부 확인
     */
    private boolean hasSpecificIdMention(String question) {
        return SPECIFIC_ID_PATTERN.matcher(question).find();
    }

    /**
     * 검색 결과 품질에 따라 제공할 상품 개수 결정 (1~3개)
     */
    private int determineProductLimit(List<SearchResult> results) {
        if (results.isEmpty()) {
            return 0;
        }

        float maxScore = results.get(0).getScore();

        // 매우 높은 관련성 (0.9 이상) -> 1개만
        if (maxScore >= 0.9f) {
            return 1;
        }
        // 높은 관련성 (0.8 이상) -> 2개
        else if (maxScore >= 0.8f) {
            return 2;
        }
        // 중간 관련성 (0.7 이상) -> 3개
        else {
            return 3;
        }
    }

    /**
     * OUT_OF_SCOPE 시 추천 액션 반환
     * 리다이렉트 없이 추천 질문만 제공
     */
    public List<ActionDto> getRecommendedActions() {
        List<ActionDto> actions = new ArrayList<>();

        // 추천 질문 예시 (리다이렉트 제거)
        actions.add(ActionDto.builder()
                .type("question")
                .label("배송은 빠른가요?")
                .payload(buildPayload("message", "배송은 빠른가요?"))
                .build());

        actions.add(ActionDto.builder()
                .type("question")
                .label("품질은 어떤가요?")
                .payload(buildPayload("message", "품질은 어떤가요?"))
                .build());

        actions.add(ActionDto.builder()
                .type("question")
                .label("가성비는 좋은가요?")
                .payload(buildPayload("message", "가성비는 좋은가요?"))
                .build());

        return actions;
    }

    private String buildPayload(String key, String value) {
        return String.format("{\"%s\":\"%s\"}", key, value);
    }
}