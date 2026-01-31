package com.curious.rag.api.application.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class PromptLoader {

    private String systemPrompt;
    private String outOfScopeTemplate;

    @PostConstruct
    public void init() throws IOException {
        this.systemPrompt = loadResource("prompts/system-prompt.txt");
        this.outOfScopeTemplate = loadResource("prompts/out-of-scope-template.txt");

        log.info("프롬프트 템플릿 로드 완료");
    }

    public String loadSystemPrompt() {
        return systemPrompt;
    }

    public String loadOutOfScopeTemplate() {
        return outOfScopeTemplate;
    }

    private String loadResource(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}