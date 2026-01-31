@echo off
REM ====================================
REM RAG 프로젝트 전체 종료 스크립트
REM ====================================

echo ====================================
echo RAG 프로젝트 종료 중...
echo ====================================
echo.

REM 1. Gradle 프로세스 종료
echo [1/3] API 서버 종료 중...
taskkill /F /FI "WINDOWTITLE eq RAG API Server*" >nul 2>&1
taskkill /F /IM java.exe /FI "COMMANDLINE eq *api-server*" >nul 2>&1
echo API 서버 종료 완료!
echo.

REM 2. React 프로세스 종료
echo [2/3] React 프론트엔드 종료 중...
taskkill /F /FI "WINDOWTITLE eq RAG Frontend*" >nul 2>&1
taskkill /F /IM node.exe /FI "COMMANDLINE eq *vite*" >nul 2>&1
echo React 프론트엔드 종료 완료!
echo.

REM 3. Docker 서비스 종료
echo [3/3] Docker 서비스 종료 중...
docker-compose down
echo Docker 서비스 종료 완료!
echo.

echo ====================================
echo 모든 서비스가 종료되었습니다.
echo ====================================
echo.
pause
