# RAG 기반 리뷰 QA 시스템 실행 가이드

## 📋 사전 준비사항

### 필수 요구사항

- **Java 17** 이상
- **Docker** 및 **Docker Compose**
- **OpenAI API Key** (또는 Gemini/DeepSeek)

### 시스템 요구사항

- **CPU:** 4 Core 이상
- **메모리:** 8GB 이상
- **디스크:** 20GB 이상

---

## 🚀 빠른 시작 (자동 스크립트)

### 한 번에 모든 서비스 시작

**Windows:**
```bash
start-all.bat
```

**Mac/Linux:**
```bash
./start-all.sh
```

이 명령으로 다음 서비스가 자동으로 시작됩니다:
- ✅ Docker (MySQL, Milvus, etcd, Minio, Attu)
- ✅ API 서버 (Port 8080)
- ✅ React 프론트엔드 (Port 3000)

**접속:**
- React UI: http://localhost:3000
- API: http://localhost:8080/api/health
- Attu (Milvus UI): http://localhost:8000

**종료:**
```bash
# Windows
stop-all.bat

# Mac/Linux
./stop-all.sh
```

**상태 확인:**
```bash
# Windows
status.bat

# Mac/Linux
./status.sh
```

---

## 📖 수동 실행 가이드

### 1. 환경 설정

```bash
# .env 파일 생성
cp .env.example .env

# .env 파일 편집 (OPENAI_API_KEY 입력 필수!)
# OPENAI_API_KEY=sk-your-actual-api-key-here
```

### 2. Docker 인프라 시작

```bash
# Windows
docker\scripts\start.bat

# 또는 직접 실행
docker-compose up -d
```

### 3. 샘플 데이터 확인

MySQL에 샘플 리뷰 데이터 5건이 자동으로 생성됩니다.

```bash
# MySQL 접속
docker-compose exec mysql mysql -u rag_user -pragpassword rag_db

# 데이터 확인
SELECT * FROM reviews;
```

**Attu (Milvus Web UI) 접속:**
- URL: http://localhost:8000
- Milvus 주소: milvus:19530 (컨테이너 내부) 또는 localhost:19530 (호스트에서 연결 시)
- 컬렉션: `review_chunks` 에서 임베딩된 데이터 확인 가능

### 4. 임베딩 배치 실행

```bash
# 리뷰 데이터를 임베딩하여 Milvus에 저장
./gradlew embedding-batch:bootRun
```

**예상 출력:**
```
=== Embedding Batch 시작 ===
미임베딩 리뷰 수: 5
진행 중... 5/5
=== Embedding Batch 완료 ===
성공: 5, 실패: 0, 전체: 5
```

### 5. API 서버 실행

```bash
./gradlew api-server:bootRun
```

**서버 시작 확인:**
```bash
# 헬스체크
curl http://localhost:8080/api/health
```

### 6. React 프론트엔드 실행 (선택)

```bash
# frontend 디렉토리로 이동
cd frontend

# 패키지 설치 (최초 1회)
npm install

# 개발 서버 실행
npm run dev

# 브라우저에서 확인
# http://localhost:3000
```

### 7. 테스트

**방법 1: React UI 사용**
- http://localhost:3000 접속
- 채팅 인터페이스에서 질문 입력
- 예: "배송은 빠른가요?", "품질은 어때요?"

**방법 2: curl 사용**
```bash
# 채팅 API 테스트
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"배송은 빠른가요?\"}"
```

---

## 📊 대량 데이터 생성 (선택)

샘플 데이터가 아닌 대량 테스트 데이터가 필요한 경우:

### Python 환경 설정

```bash
# 가상환경 생성 (선택사항)
python -m venv venv

# Windows
venv\Scripts\activate

# Mac/Linux
source venv/bin/activate

# 필수 패키지 설치
pip install -r scripts/requirements.txt
```

### 가라 리뷰 데이터 생성

```bash
# 기본 사용 (10만건, 상품 5000개)
python scripts/generate_reviews.py --count 100000

# 적은 데이터로 테스트 (1만건, 상품 1000개)
python scripts/generate_reviews.py --count 10000 --products 1000

# 대량 데이터 (100만건, 상품 1만개)
python scripts/generate_reviews.py --count 1000000 --products 10000
```

**생성 데이터 특징:**
- 평점 분포: 4-5점 (65%), 3점 (25%), 1-2점 (10%)
- 리뷰 길이: 짧은 리뷰와 긴 리뷰 혼합
- 날짜: 최근 1년 이내 랜덤 분포
- 인기 상품: 상위 20% 상품에 더 많은 리뷰 집중

### 임베딩 배치 실행

데이터 생성 후 반드시 임베딩 배치를 실행하세요:

```bash
./gradlew embedding-batch:bootRun
```

**대량 데이터 임베딩 시 주의사항:**
- 10만건 기준 약 30분~1시간 소요 (LLM API 속도에 따라 다름)
- Gemini API는 무료 할당량 제한이 있으므로 대량 데이터는 유료 키 권장
- 배치 크기 조정: `embedding-batch/src/main/resources/application.yml`

상세한 내용은 [scripts/README.md](scripts/README.md) 및 [docs/11_FAKE_REVIEW_DATA.md](docs/11_FAKE_REVIEW_DATA.md) 참고

---

## 🛠️ 트러블슈팅

### Milvus 연결 실패

```bash
# Milvus 상태 확인
docker-compose ps milvus

# 재시작
docker-compose restart milvus

# 로그 확인
docker-compose logs milvus
```

### OpenAI API 오류

1. API Key 확인: `.env` 파일의 `OPENAI_API_KEY` 확인
2. Rate Limit: 잠시 대기 후 재시도
3. 잔액 확인: OpenAI 대시보드에서 크레딧 확인

### 임베딩 배치 실패

```bash
# MySQL 연결 확인
docker-compose exec mysql mysqladmin ping

# Milvus 연결 확인
curl http://localhost:9091/healthz

# application.yml 설정 확인
```

---

## 📚 API 문서

### POST /api/chat

**요청:**
```json
{
  "message": "배송은 빠른가요?"
}
```

**응답 (성공):**
```json
{
  "message": "네, 대부분의 리뷰에서 배송이 빠르다고 합니다...",
  "actions": [
    {
      "type": "redirect",
      "label": "상품 product-123 보기",
      "payload": "{\"url\":\"/products/product-123\"}"
    }
  ],
  "metadata": {
    "searchResultCount": 5,
    "maxScore": 0.85,
    "model": "gpt-4o-mini",
    "totalTokens": 230
  }
}
```

**응답 (OUT_OF_SCOPE):**
```json
{
  "message": "죄송합니다. 리뷰 데이터에서 관련 정보를 찾을 수 없습니다...",
  "actions": [
    {
      "type": "question",
      "label": "배송은 빠른가요?",
      "payload": "{\"message\":\"배송은 빠른가요?\"}"
    }
  ]
}
```

---

## 🔧 설정 파일

### api-server/src/main/resources/application.yml

```yaml
rag:
  top-k: 5                    # Vector Search 결과 개수
  relevance-threshold: 0.7    # 관련성 판단 임계값
  max-context-tokens: 2000    # Context 최대 토큰
  llm-temperature: 0.7        # LLM temperature
  llm-max-tokens: 500         # LLM 최대 토큰
```

### embedding-batch/src/main/resources/application.yml

```yaml
batch:
  chunk-size: 500             # 청크 크기 (토큰)
  chunk-overlap: 100          # 청크 overlap (토큰)
  embedding-batch-size: 100   # 배치 크기
  embedding-version: v1       # 임베딩 버전
```

---

## 🛑 종료

```bash
# Windows
docker\scripts\stop.bat

# 또는
docker-compose down

# 데이터 완전 삭제 (주의!)
docker-compose down -v
```

---

## 📁 프로젝트 구조

```
rag/
├── common/                  # 공통 모듈 (예외, 유틸리티)
├── domain/                  # 도메인 모델, Port 인터페이스
├── infrastructure/          # Milvus, Gemini, MySQL Adapter
├── api-server/              # REST API
├── embedding-batch/         # 임베딩 배치
├── frontend/                # React 프론트엔드 (Vite)
├── scripts/                 # Python 스크립트
│   ├── generate_reviews.py # 가라 데이터 생성
│   ├── requirements.txt    # Python 패키지
│   └── README.md           # 스크립트 사용법
├── docker-compose.yml      # Docker 설정
├── .env                    # 환경 변수
└── RUNBOOK.md             # 실행 가이드 (이 파일)
```

---

## 📖 추가 문서

- [docs/README.md](docs/README.md) - 프로젝트 최상위 기준
- [docs/00_MASTER_PROMPT.md](docs/00_MASTER_PROMPT.md) - 역할 정의
- [docs/06_RAG_PIPELINE.md](docs/06_RAG_PIPELINE.md) - RAG 파이프라인 상세
- [docs/11_FAKE_REVIEW_DATA.md](docs/11_FAKE_REVIEW_DATA.md) - 가라 데이터 생성 가이드
- [scripts/README.md](scripts/README.md) - Python 스크립트 상세 사용법