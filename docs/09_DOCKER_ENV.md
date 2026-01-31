# 🐳 Docker 환경

## 컨테이너 구성

### 인프라 서비스

- **MySQL 8.0** (Port 3306)
  - 리뷰 데이터 저장
  - Database: `rag_db`
  - User: `rag_user` / Password: `ragpassword`

- **Milvus Standalone** (Port 19530, 9091)
  - 벡터 임베딩 저장 및 검색
  - 컬렉션: `review_chunks`
  - 임베딩 차원: 768 (text-embedding-004)

- **etcd** (Port 2379)
  - Milvus 메타데이터 저장

- **Minio** (Port 9000, 9001)
  - Milvus 객체 스토리지

- **Attu** (Port 8000)
  - Milvus Web UI 관리 도구
  - URL: http://localhost:8000
  - Milvus 연결: milvus:19530

### 애플리케이션 서비스

- **API Server** (Port 8080)
  - RAG 기반 채팅 API 제공
  - Spring Boot 3.2.0

- **Embedding Batch**
  - 리뷰 데이터 임베딩 및 Milvus 저장
  - 수동 실행: `./gradlew embedding-batch:bootRun`

## 서비스 포트 정리

| 서비스 | 포트 | 용도 |
|--------|------|------|
| MySQL | 3306 | 데이터베이스 |
| Milvus | 19530 | gRPC API |
| Milvus | 9091 | Health Check |
| Minio | 9000 | API |
| Minio | 9001 | Console |
| Attu | 8000 | Milvus Web UI |
| API Server | 8080 | REST API |
| React | 3000 | 프론트엔드 |
