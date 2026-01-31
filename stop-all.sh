#!/bin/bash
# ====================================
# RAG 프로젝트 전체 종료 스크립트
# ====================================

echo "===================================="
echo "RAG 프로젝트 종료 중..."
echo "===================================="
echo ""

# PID 디렉토리 확인
mkdir -p .pids

# 1. API 서버 종료
echo "[1/3] API 서버 종료 중..."
if [ -f .pids/api-server.pid ]; then
    API_PID=$(cat .pids/api-server.pid)
    if ps -p $API_PID > /dev/null 2>&1; then
        kill $API_PID
        echo "✅ API 서버 종료 완료! (PID: $API_PID)"
    else
        echo "⚠️  API 서버가 실행 중이지 않습니다."
    fi
    rm .pids/api-server.pid
else
    # PID 파일이 없으면 프로세스 이름으로 찾아서 종료
    pkill -f "api-server:bootRun" 2>/dev/null && echo "✅ API 서버 종료 완료!" || echo "⚠️  API 서버가 실행 중이지 않습니다."
fi
echo ""

# 2. React 프론트엔드 종료
echo "[2/3] React 프론트엔드 종료 중..."
if [ -f .pids/frontend.pid ]; then
    FRONTEND_PID=$(cat .pids/frontend.pid)
    if ps -p $FRONTEND_PID > /dev/null 2>&1; then
        kill $FRONTEND_PID
        echo "✅ React 프론트엔드 종료 완료! (PID: $FRONTEND_PID)"
    else
        echo "⚠️  React 프론트엔드가 실행 중이지 않습니다."
    fi
    rm .pids/frontend.pid
else
    # PID 파일이 없으면 프로세스 이름으로 찾아서 종료
    pkill -f "vite" 2>/dev/null && echo "✅ React 프론트엔드 종료 완료!" || echo "⚠️  React 프론트엔드가 실행 중이지 않습니다."
fi
echo ""

# 3. Docker 서비스 종료
echo "[3/3] Docker 서비스 종료 중..."
docker-compose down
echo "✅ Docker 서비스 종료 완료!"
echo ""

echo "===================================="
echo "✅ 모든 서비스가 종료되었습니다."
echo "===================================="
echo ""
