package com.curious.rag.infrastructure.adapter.llm.openai;

import com.curious.rag.common.exception.LlmException;
import com.curious.rag.domain.port.llm.LlmPort;
import com.curious.rag.domain.port.llm.LlmRequest;
import com.curious.rag.domain.port.llm.LlmResponse;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "llm", name = "provider", havingValue = "openai", matchIfMissing = true)
public class OpenAiLlmAdapter implements LlmPort {

    private final OpenAiProperties properties;

    @Override
    public LlmResponse generate(LlmRequest request) {
        try {
            OpenAiService service = new OpenAiService(
                    properties.getApiKey(),
                    Duration.ofSeconds(properties.getTimeout())
            );

            // 메시지 구성
            List<ChatMessage> messages = buildMessages(request);

            // Chat Completion 요청
            ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                    .model(properties.getChatModel())
                    .messages(messages)
                    .temperature((double) request.getTemperature())
                    .maxTokens(request.getMaxTokens())
                    .build();

            ChatCompletionResult result = service.createChatCompletion(completionRequest);

            // 응답 파싱
            String responseText = result.getChoices().get(0).getMessage().getContent();

            return LlmResponse.builder()
                    .text(responseText)
                    .promptTokens((int) result.getUsage().getPromptTokens())
                    .completionTokens((int) result.getUsage().getCompletionTokens())
                    .model(result.getModel())
                    .build();

        } catch (Exception e) {
            log.error("OpenAI LLM 호출 실패", e);
            throw new LlmException("OpenAI LLM 호출 중 오류 발생", e);
        }
    }

    @Override
    public String getModelName() {
        return properties.getChatModel();
    }

    private List<ChatMessage> buildMessages(LlmRequest request) {
        List<ChatMessage> messages = new ArrayList<>();

        // System Prompt
        messages.add(new ChatMessage(
                ChatMessageRole.SYSTEM.value(),
                request.getSystemPrompt()
        ));

        // User Message (Context 포함)
        String fullPrompt = request.buildFullPrompt();
        messages.add(new ChatMessage(
                ChatMessageRole.USER.value(),
                fullPrompt
        ));

        return messages;
    }
}