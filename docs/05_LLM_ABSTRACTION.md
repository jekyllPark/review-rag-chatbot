# 🤖 LLM 추상화 전략

## Interface
public interface LlmClient {
LlmResponse generate(LlmRequest request);
}

---

## 구현체
- OpenAiClient
- GeminiClient
- DeepSeekClient

---

## 규칙
- 모델명, temperature, maxTokens는 config
- Prompt Template은 코드 외부 관리
