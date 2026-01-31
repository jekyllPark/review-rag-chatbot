package com.curious.rag.api.interfaces.api;

import com.curious.rag.api.application.service.RagPipelineService;
import com.curious.rag.api.interfaces.api.dto.ChatRequest;
import com.curious.rag.api.interfaces.api.dto.ChatResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class ChatController {

    private final RagPipelineService ragPipelineService;

    /**
     * 채팅 메시지 처리
     * POST /api/chat
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("채팅 요청: {}", request.getMessage());

        ChatResponse response = ragPipelineService.processQuestion(request);

        return ResponseEntity.ok(response);
    }
}
