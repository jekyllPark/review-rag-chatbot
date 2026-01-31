@echo off
echo === RAG 시스템 시작 ===

REM 환경 변수 확인
if not exist .env (
    echo ❌ .env 파일이 없습니다. .env.example을 복사해서 .env를 생성하세요.
    exit /b 1
)

REM Docker Compose 실행
echo 🐳 Docker 컨테이너 시작 중...
docker-compose up -d mysql etcd minio milvus

REM 헬스체크 대기
echo ⏳ MySQL 헬스체크 대기 중...
:wait_mysql
docker-compose exec -T mysql mysqladmin ping -h localhost --silent >nul 2>&1
if errorlevel 1 (
    timeout /t 2 >nul
    goto wait_mysql
)
echo ✅ MySQL 준비 완료

echo ⏳ Milvus 헬스체크 대기 중...
:wait_milvus
curl -f http://localhost:9091/healthz >nul 2>&1
if errorlevel 1 (
    timeout /t 2 >nul
    goto wait_milvus
)
echo ✅ Milvus 준비 완료

echo.
echo === 인프라 시작 완료 ===
echo MySQL: localhost:3306
echo Milvus: localhost:19530
echo Minio Console: http://localhost:9001
echo.
echo 다음 단계:
echo 1. 임베딩 배치 실행: gradlew embedding-batch:bootRun
echo 2. API 서버 실행: gradlew api-server:bootRun