@echo off
REM ====================================
REM RAG 프로젝트 상태 확인 스크립트
REM ====================================

echo ====================================
echo RAG 프로젝트 상태 확인
echo ====================================
echo.

echo [Docker 서비스]
docker-compose ps
echo.

echo [API 서버 - Port 8080]
curl -s http://localhost:8080/api/health 2>nul
if errorlevel 1 (
    echo ❌ API 서버가 응답하지 않습니다.
) else (
    echo ✅ API 서버 실행 중
)
echo.

echo [React 프론트엔드 - Port 3000]
curl -s http://localhost:3000 >nul 2>&1
if errorlevel 1 (
    echo ❌ React 프론트엔드가 응답하지 않습니다.
) else (
    echo ✅ React 프론트엔드 실행 중
)
echo.

echo ====================================
echo 서비스 URL:
echo ====================================
echo - React UI:  http://localhost:3000
echo - API:       http://localhost:8080/api/health
echo - MySQL:     localhost:3306
echo - Milvus:    localhost:19530
echo.
pause
