# 🧠 RAG 파이프라인 (Retrieval-gated)

1) 사용자 질문 수신
2) 질문 임베딩 생성
3) Milvus Vector Search (topK)
4) 관련성 판단 (threshold 기반)
    - if OUT_OF_SCOPE: 답변 불가 템플릿 반환 + 추천 액션 제공
    - else: 다음 단계 진행
5) Context 구성 (출처/점수 포함, 길이 제한)
6) LLM 호출 (System/User/Context 분리)
7) 서버에서 action 생성/검증(LLM이 임의 JSON 만들지 않게)
