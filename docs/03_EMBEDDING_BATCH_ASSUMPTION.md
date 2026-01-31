# 📌 Embedding Batch Assumptions

## 핵심 전제
- 임베딩은 배치 서버에서만 수행
- 초기 1회 전체 임베딩
- 필요 시 수동 재실행

🚫 사용하지 않음
- 실시간 임베딩
- 주기적 full re-embedding

---

## 데이터 흐름
MySQL → Embedding Batch → Milvus

---

## Chunk 정책
- size: 500 tokens
- overlap: 100 tokens

---

## 필수 필드
embedding_status
embedding_model
embedding_version
last_embedded_at
