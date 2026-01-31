# 🧪 가라 리뷰 데이터 생성 가이드

## 목표
- MySQL에 리뷰 데이터를 대량 적재(10만~100만)하여
  임베딩 배치 + Milvus 검색 + RAG 응답을 검증한다.

## 최소 테이블 스키마
- review_id (PK)
- product_id
- user_id
- rating (1~5)
- review_text (TEXT)
- created_at (DATETIME)

## 생성 방식(권장)
- Python Faker로 CSV 생성 → MySQL LOAD DATA INFILE
- rating 분포: 4~5 (65%), 3 (25%), 1~2 (10%)
- 텍스트 길이: 짧은 1~2문장 + 긴 3~6문장 혼합

## 완료 조건
- N건 생성 후 product_id 기준으로 검색 시 다양한 문장이 나오도록
- 동일 product_id에 리뷰가 충분히 쌓이도록(예: 상품 5천개 기준 평균 20리뷰)
