# 🐾 BOLD_PAWS - RAG 기반 리뷰 QA 시스템

> AI 챗봇이 상품 리뷰를 분석하여 고객 질문에 즉시 답변합니다.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://react.dev/)
[![Milvus](https://img.shields.io/badge/Milvus-2.3.4-blue.svg)](https://milvus.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📋 목차

- [프로젝트 소개](#-프로젝트-소개)
- [주요 기능](#-주요-기능)
- [시스템 아키텍처](#-시스템-아키텍처)
- [기술 스택](#-기술-스택)
- [패키지 구조](#-패키지-구조)
- [빠른 시작](#-빠른-시작)
- [스크린샷](#-스크린샷)
- [문서](#-문서)

## 🎯 프로젝트 소개

**BOLD_PAWS**는 RAG (Retrieval-Augmented Generation) 기반의 스마트한 리뷰 QA 시스템입니다.
대량의 상품 리뷰 데이터를 벡터 임베딩으로 변환하여 Milvus에 저장하고, 사용자 질문에 대해 관련성 높은 리뷰를 검색하여
LLM(Gemini)을 통해 자연스러운 답변을 생성합니다.

### 핵심 특징

- 🎯 **정확한 답변**: Retrieval-gated 방식으로 관련성 없는 질문 필터링
- ⚡ **빠른 검색**: Milvus 벡터 DB를 활용한 고속 유사도 검색
- 🤖 **스마트 분류**: 질문 타입 자동 분류 (인사말/일반대화/제품질문)
- 📱 **반응형 UI**: 모바일/태블릿/데스크톱 최적화
- 🔄 **실시간 처리**: 스트리밍 없이도 빠른 응답 제공

## ✨ 주요 기능

### 1. 지능형 질문 분류
- **GREETING**: 인사말 자동 감지 (안녕, 반갑다 등)
- **GENERAL**: 일반 대화 필터링 (날씨, 시간 등)
- **PRODUCT_REVIEW**: 제품/리뷰 관련 질문 처리
- **특정 ID 언급 감지**: `review-00000085` 같은 ID 언급 시 리다이렉트 제외

### 2. 유동적 상품 추천
검색 결과 점수에 따라 1~3개의 관련 상품을 추천:
- **0.9 이상**: 1개 (매우 정확한 매치)
- **0.8~0.9**: 2개 (높은 관련성)
- **0.7~0.8**: 3개 (중간 관련성)
- **0.7 미만**: 리다이렉트 제공 안 함

### 3. Retrieval-gated 방식
- Threshold 기반 관련성 판단 (기본값: 0.7)
- 관련성 낮은 질문은 OUT_OF_SCOPE 처리
- 추천 질문 제공으로 UX 개선

## 🏗️ 시스템 아키텍처

### 전체 구조

```
┌─────────────┐
│  React UI   │  Port 3000
│  (Frontend) │
└──────┬──────┘
       │ HTTP
┌──────▼──────────────────────────────────────────────────┐
│  API Server (Spring Boot) - Port 8080                   │
│  ┌────────────────────────────────────────────────────┐ │
│  │  RAG Pipeline Service                              │ │
│  │  ┌──────────────┐  ┌────────────────┐             │ │
│  │  │ Question     │  │ Threshold      │             │ │
│  │  │ Classifier   │  │ Validator      │             │ │
│  │  └──────────────┘  └────────────────┘             │ │
│  │  ┌──────────────┐  ┌────────────────┐             │ │
│  │  │ Context      │  │ Action         │             │ │
│  │  │ Builder      │  │ Extractor      │             │ │
│  │  └──────────────┘  └────────────────┘             │ │
│  └────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────┐ │
│  │  Infrastructure Layer (Hexagonal Architecture)     │ │
│  │  ┌──────────────┐  ┌────────────────┐             │ │
│  │  │ Gemini       │  │ Milvus         │             │ │
│  │  │ Adapter      │  │ Adapter        │             │ │
│  │  └──────────────┘  └────────────────┘             │ │
│  │  ┌──────────────┐                                  │ │
│  │  │ MySQL        │                                  │ │
│  │  │ Adapter      │                                  │ │
│  │  └──────────────┘                                  │ │
│  └────────────────────────────────────────────────────┘ │
└──────┬───────────────────┬──────────────────┬──────────┘
       │                   │                  │
┌──────▼─────┐      ┌──────▼──────┐    ┌─────▼──────┐
│  Gemini    │      │   Milvus    │    │   MySQL    │
│  API       │      │ (Vector DB) │    │            │
│            │      │ Port 19530  │    │ Port 3306  │
│ Embedding  │      │             │    │            │
│ & Chat     │      │ + etcd      │    │  Review    │
│            │      │ + Minio     │    │  Data      │
└────────────┘      │ + Attu:8000 │    └────────────┘
                    └─────────────┘
┌─────────────────────────────────────────────────────────┐
│  Embedding Batch (Standalone)                          │
│  - 주기적으로 pending 리뷰를 임베딩하여 Milvus에 저장 │
└─────────────────────────────────────────────────────────┘
```

### RAG 파이프라인 플로우

```
User Question
     │
     ▼
┌─────────────────┐
│ 0. Question     │ ─► GREETING/GENERAL → OUT_OF_SCOPE
│    Classifier   │    (인사말/일반대화)    + 추천 질문
└────────┬────────┘
         │ PRODUCT_REVIEW
         ▼
┌─────────────────┐
│ 1. Embedding    │ ─► Gemini text-embedding-004
│                 │    question → vector[768]
└────────┬────────┘
         ▼
┌─────────────────┐
│ 2. Vector       │ ─► Milvus similarity search
│    Search       │    top-k=5, score >= 0.0
└────────┬────────┘
         ▼
┌─────────────────┐
│ 3. Threshold    │ ─► max(score) >= 0.7?
│    Validation   │    NO → OUT_OF_SCOPE
└────────┬────────┘
         │ YES
         ▼
┌─────────────────┐
│ 4. Context      │ ─► 검색 결과 → Context 구성
│    Building     │    (question + review chunks)
└────────┬────────┘
         ▼
┌─────────────────┐
│ 5. LLM          │ ─► Gemini gemini-2.5-flash
│    Generation   │    Context → Answer
└────────┬────────┘
         ▼
┌─────────────────┐
│ 6. Action       │ ─► 특정 ID 언급? → 리다이렉트 ✗
│    Extraction   │    score >= 0.9 → 1개
│                 │    score >= 0.8 → 2개
│                 │    score >= 0.7 → 3개
└────────┬────────┘
         ▼
     Response
```

## 🛠️ 기술 스택

### Backend

| 카테고리 | 기술 | 버전 | 용도 |
|---------|------|------|------|
| **Language** | Java | 17 | 주 개발 언어 |
| **Framework** | Spring Boot | 3.2.0 | 애플리케이션 프레임워크 |
| | Spring Data JPA | 3.2.0 | ORM |
| **Database** | MySQL | 8.0 | 리뷰 데이터 저장 |
| **Vector DB** | Milvus | 2.3.4 | 벡터 임베딩 저장/검색 |
| | etcd | 3.5.5 | Milvus 메타데이터 |
| | Minio | 2023-03 | Milvus 객체 스토리지 |
| | Attu | 2.3 | Milvus Web UI |
| **LLM** | Google Gemini | 2.5-flash | 임베딩 & 답변 생성 |
| | text-embedding-004 | - | 768차원 임베딩 |
| **Build** | Gradle | 8.x | 빌드 도구 |
| **Architecture** | Hexagonal | - | Ports & Adapters 패턴 |

### Frontend

| 카테고리 | 기술 | 버전 | 용도 |
|---------|------|------|------|
| **Framework** | React | 18 | UI 프레임워크 |
| **Language** | TypeScript | 5.x | 타입 안정성 |
| **Build** | Vite | 5.x | 빌드 도구 |
| **Styling** | CSS3 | - | 반응형 디자인 |

### DevOps & Tools

| 카테고리 | 기술 | 용도 |
|---------|------|------|
| **Container** | Docker, Docker Compose | 로컬 개발 환경 |
| **Data Gen** | Python, Faker | 테스트 데이터 생성 |

## 📦 패키지 구조

### 백엔드 (Hexagonal Architecture)

```
rag/
├── common/                          # 공통 모듈
│   └── src/main/java/com/curious/rag/common/
│       ├── exception/              # 커스텀 예외
│       └── util/                   # 유틸리티
│
├── domain/                          # 도메인 레이어 (핵심 비즈니스)
│   └── src/main/java/com/curious/rag/domain/
│       ├── model/                  # 도메인 모델
│       │   ├── Context.java
│       │   ├── SearchResult.java
│       │   └── Chunk.java
│       └── port/                   # 포트 인터페이스
│           ├── embedding/          # 임베딩 포트
│           ├── llm/                # LLM 포트
│           └── vectordb/           # 벡터 DB 포트
│
├── infrastructure/                  # 인프라 레이어 (어댑터)
│   └── src/main/java/com/curious/rag/infrastructure/
│       ├── adapter/
│       │   ├── llm/gemini/        # Gemini 어댑터
│       │   │   ├── GeminiEmbeddingAdapter.java
│       │   │   └── GeminiChatAdapter.java
│       │   ├── milvus/            # Milvus 어댑터
│       │   │   ├── MilvusAdapter.java
│       │   │   └── MilvusClientWrapper.java
│       │   └── mysql/             # MySQL 어댑터
│       │       └── ReviewJpaRepository.java
│       └── config/                # 인프라 설정
│
├── api-server/                      # API 레이어
│   └── src/main/java/com/curious/rag/api/
│       ├── interfaces/api/         # REST Controller
│       │   ├── ChatController.java
│       │   ├── HealthController.java
│       │   └── dto/
│       │       ├── ChatRequest.java
│       │       ├── ChatResponse.java
│       │       └── ActionDto.java
│       ├── application/service/    # 애플리케이션 서비스
│       │   ├── RagPipelineService.java       # 🎯 메인 파이프라인
│       │   ├── QuestionClassifier.java       # 질문 분류
│       │   ├── ThresholdValidator.java       # 관련성 검증
│       │   ├── ContextBuilder.java           # Context 구성
│       │   ├── ActionExtractor.java          # 액션 추출
│       │   └── PromptLoader.java             # 프롬프트 관리
│       └── config/                 # 애플리케이션 설정
│           └── RagProperties.java
│
└── embedding-batch/                 # 배치 레이어
    └── src/main/java/com/curious/rag/batch/
        ├── runner/                 # 배치 실행
        │   └── EmbeddingBatchRunner.java
        └── service/                # 배치 서비스
            ├── ChunkingService.java
            ├── EmbeddingService.java
            └── MilvusInsertService.java
```

### 핵심 클래스 역할

| 클래스 | 역할 |
|--------|------|
| **RagPipelineService** | RAG 전체 플로우 조율 (Step 0~6) |
| **QuestionClassifier** | 질문 타입 분류 (GREETING/GENERAL/PRODUCT_REVIEW) |
| **ThresholdValidator** | 검색 결과 관련성 검증 (threshold 0.7) |
| **ContextBuilder** | LLM에 전달할 Context 구성 |
| **ActionExtractor** | 사용자 액션 생성 (리다이렉트 1~3개) |
| **GeminiEmbeddingAdapter** | text-embedding-004로 벡터화 |
| **GeminiChatAdapter** | gemini-2.5-flash로 답변 생성 |
| **MilvusAdapter** | 벡터 검색 (top-k, threshold) |

## 🚀 빠른 시작

### 사전 준비

- **Java 17** 이상
- **Docker** 및 **Docker Compose**
- **Node.js 18** 이상
- **Gemini API Key** ([Google AI Studio](https://aistudio.google.com/))

### 1. 환경 설정

```bash
# .env 파일 생성
cp .env.example .env

# .env 파일 편집 (API Key 입력 필수)
GEMINI_API_KEY=your-actual-api-key-here
```

### 2. 전체 시스템 시작 (자동)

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

### 3. 접속

- **React UI**: http://localhost:3000
- **API Health Check**: http://localhost:8080/api/health
- **Attu (Milvus UI)**: http://localhost:8000

### 4. 테스트

**React UI에서:**
- "배송은 빠른가요?" → 관련 리뷰 기반 답변 + 상품 리다이렉트
- "안녕하세요" → 추천 질문 제공
- "review-00000001 어때?" → 특정 리뷰 설명 (리다이렉트 없음)

**curl로:**
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "배송은 빠른가요?"}'
```

### 5. 종료

**Windows:**
```bash
stop-all.bat
```

**Mac/Linux:**
```bash
./stop-all.sh
```

## 📊 대량 데이터 생성 (선택)

샘플 데이터 5건이 아닌 대량 테스트 데이터가 필요한 경우:

### Python 환경 설정

```bash
# 가상환경 생성
python -m venv venv

# Windows
venv\Scripts\activate

# Mac/Linux
source venv/bin/activate

# 패키지 설치
pip install -r scripts/requirements.txt
```

### 가짜 리뷰 데이터 생성

```bash
# 1만건 생성 (테스트용)
python scripts/generate_reviews.py --count 10000 --products 1000

# 10만건 생성 (실전용)
python scripts/generate_reviews.py --count 100000 --products 5000
```

**생성 데이터 특징:**
- 평점 분포: 4-5점 (65%), 3점 (25%), 1-2점 (10%)
- 리뷰 길이: 짧은/긴 리뷰 혼합
- 날짜: 최근 1년 이내 랜덤

생성 후 반드시 임베딩 배치 실행:
```bash
./gradlew embedding-batch:bootRun
```

## 📸 스크린샷

### 메인 화면
![Main Screen](docs/images/main-screen.png)
*채팅 인터페이스 - BOLD_PAWS 브랜드 & 반응형 디자인*

### 제품 질문 응답
![Product Question](docs/images/product-question.png)
*"배송은 빠른가요?" 질문에 대한 답변 + 관련 상품 보기 버튼*

### OUT_OF_SCOPE 처리
![Out of Scope](docs/images/out-of-scope.png)
*인사말 또는 관련 없는 질문에 대한 추천 질문 제공*

### Milvus 관리 UI (Attu)
![Attu UI](docs/images/attu-ui.png)
*http://localhost:8000 - 임베딩된 벡터 데이터 확인*

### 반응형 디자인
![Responsive Design](docs/images/responsive.png)
*모바일/태블릿/데스크톱 반응형 레이아웃*

> 📌 **스크린샷 추가 방법**: `docs/images/` 디렉토리에 스크린샷을 추가하세요.

## 📚 문서

상세한 문서는 [docs/](./docs/) 디렉토리 참고:

- **[RUNBOOK.md](./RUNBOOK.md)** - 실행 가이드
- **[docs/README.md](./docs/README.md)** - 문서 인덱스
- **[docs/04_ARCHITECTURE_GUIDE.md](./docs/04_ARCHITECTURE_GUIDE.md)** - 아키텍처 상세
- **[docs/06_RAG_PIPELINE.md](./docs/06_RAG_PIPELINE.md)** - RAG 파이프라인 플로우
- **[docs/08_API_CONTRACT.md](./docs/08_API_CONTRACT.md)** - API 명세
- **[docs/09_DOCKER_ENV.md](./docs/09_DOCKER_ENV.md)** - Docker 환경 설정
- **[docs/11_FAKE_REVIEW_DATA.md](./docs/11_FAKE_REVIEW_DATA.md)** - 테스트 데이터 생성

## 🔧 설정

### API 서버 설정 (application.yml)

```yaml
rag:
  top-k: 5                    # Vector Search 결과 개수
  relevance-threshold: 0.7    # 관련성 판단 임계값 (0.0~1.0)
  max-context-tokens: 2000    # Context 최대 토큰
  llm-temperature: 0.7        # LLM temperature
  llm-max-tokens: 500         # LLM 최대 응답 토큰
```

### 임베딩 배치 설정 (application.yml)

```yaml
batch:
  chunk-size: 500             # 청크 크기 (토큰)
  chunk-overlap: 100          # 청크 overlap (토큰)
  embedding-batch-size: 100   # 배치 크기
  embedding-version: v1       # 임베딩 버전
```

## 🌐 포트 정리

| 서비스 | 포트 | 용도 |
|--------|------|------|
| React 프론트엔드 | 3000 | 사용자 UI |
| API 서버 | 8080 | REST API |
| Attu (Milvus UI) | 8000 | Milvus 관리 |
| MySQL | 3306 | 리뷰 데이터 |
| Milvus | 19530 | 벡터 검색 |
| Milvus Health | 9091 | 헬스체크 |
| Minio | 9000-9001 | 객체 스토리지 |

## 🔧 트러블슈팅

### Docker 연결 실패

```bash
# Docker Desktop이 실행 중인지 확인
docker info

# 서비스 재시작
docker-compose restart
```

### API 서버 포트 충돌

```bash
# Windows
netstat -ano | findstr :8080
taskkill /F /PID <PID>

# Mac/Linux
lsof -i :8080
kill -9 <PID>
```

### Gemini API 오류

1. `.env` 파일의 `GEMINI_API_KEY` 확인
2. API 할당량 확인: https://aistudio.google.com/
3. `api-server/src/main/resources/application.yml`에서 설정 확인

## 👤 작성자

**parkj** - Curious Developer

---
