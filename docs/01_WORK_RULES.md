# 🧠 Claude Code 작업 규칙

## ❗ 절대 규칙
- 추측 금지
- 모르면 질문
- 기존 구조 변경 시 이유 설명

---

## 🧱 아키텍처 원칙
- Clean / Hexagonal Architecture
- LLM, VectorDB, DB는 Adapter로 분리
- Application → Domain → Infra 단방향

---

## 📦 패키지 기본 구조
com.curious.rag
├─ application
├─ domain
├─ infrastructure
├─ interfaces
└─ common
