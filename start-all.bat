@echo off
REM ====================================
REM RAG 프로젝트 전체 시작 스크립트
REM ====================================

echo ====================================
echo RAG 프로젝트 시작 중...
echo ====================================
echo.

REM 1. Docker 서비스 확인 및 시작
echo [1/3] Docker 서비스 시작 중...
docker-compose ps >nul 2>&1
if errorlevel 1 (
    echo Docker가 실행되지 않았습니다. Docker를 먼저 시작해주세요.
    pause
    exit /b 1
)

docker-compose up -d
if errorlevel 1 (
    echo Docker 시작 실패!
    pause
    exit /b 1
)

echo Docker 서비스 시작 완료!
echo - MySQL: localhost:3306
echo - Milvus: localhost:19530
echo.

REM 2. API 서버 시작 (새 창에서)
echo [2/3] API 서버 시작 중...
start "RAG API Server" cmd /c "gradlew.bat api-server:bootRun"
echo API 서버 시작 중... (새 창)
echo - Port: 8080
echo.

REM 3. React 프론트엔드 시작 (새 창에서)
echo [3/3] React 프론트엔드 시작 중...
cd frontend
if not exist node_modules (
    echo npm 패키지 설치 중...
    call npm install
)
start "RAG Frontend" cmd /c "npm run dev"
cd ..
echo React 프론트엔드 시작 중... (새 창)
echo - Port: 3000
echo.

REM 대기 시간
echo 서비스 시작 대기 중... (30초)
timeout /t 30 /nobreak >nul

echo.
echo ====================================
echo 모든 서비스가 시작되었습니다!
echo ====================================
echo.
echo 서비스 접속 정보:
echo - React UI:  http://localhost:3000
echo - API:       http://localhost:8080/api/health
echo - MySQL:     localhost:3306
echo - Milvus:    localhost:19530
echo.
echo 종료하려면 stop-all.bat를 실행하세요.
echo.
pause
