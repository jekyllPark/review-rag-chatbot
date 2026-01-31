# 가라 리뷰 데이터 생성 스크립트

## 설치

```bash
# Python 가상환경 생성 (선택사항)
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate

# 필수 패키지 설치
pip install -r scripts/requirements.txt
```

## 사용법

### 기본 사용 (10만건 생성)

```bash
python scripts/generate_reviews.py --count 100000
```

### 옵션 설정

```bash
# 1만건 생성, 상품 1000개
python scripts/generate_reviews.py --count 10000 --products 1000

# 호스트 및 포트 지정
python scripts/generate_reviews.py --count 50000 --host localhost --port 3306

# 모든 옵션
python scripts/generate_reviews.py \
  --count 100000 \
  --products 5000 \
  --host localhost \
  --port 3306 \
  --user rag_user \
  --password ragpassword \
  --database rag_db
```

## 옵션 설명

- `--count`: 생성할 리뷰 수 (기본값: 100000)
- `--products`: 상품 수 (기본값: 5000)
- `--host`: MySQL 호스트 (기본값: localhost)
- `--port`: MySQL 포트 (기본값: 3306)
- `--user`: MySQL 사용자 (기본값: rag_user)
- `--password`: MySQL 비밀번호 (기본값: ragpassword)
- `--database`: MySQL 데이터베이스 (기본값: rag_db)

## 생성 데이터 특징

- 평점 분포: 4-5점 (65%), 3점 (25%), 1-2점 (10%)
- 리뷰 길이: 짧은 리뷰와 긴 리뷰 혼합
- 날짜: 최근 1년 이내 랜덤
- 인기 상품: 상위 20% 상품에 더 많은 리뷰 집중

## 실행 후

리뷰 생성 후 임베딩 배치를 실행하세요:

```bash
./gradlew embedding-batch:bootRun
```
