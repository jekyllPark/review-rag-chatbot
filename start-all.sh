#!/bin/bash
# ====================================
# RAG 프로젝트 전체 시작 스크립트
# ====================================

set -e

echo "===================================="
echo "RAG 프로젝트 시작 중..."
echo "===================================="
echo ""

# 1. Docker 서비스 확인 및 시작
echo "[1/3] Docker 서비스 시작 중..."
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker가 실행되지 않았습니다. Docker를 먼저 시작해주세요."
    exit 1
fi

docker-compose up -d
echo "✅ Docker 서비스 시작 완료!"
echo "  - MySQL: localhost:3306"
echo "  - Milvus: localhost:19530"
echo ""

# 2. API 서버 시작 (백그라운드)
echo "[2/3] API 서버 시작 중..."
./gradlew api-server:bootRun > logs/api-server.log 2>&1 &
API_PID=$!
echo $API_PID > .pids/api-server.pid
echo "✅ API 서버 시작 중... (PID: $API_PID)"
echo "  - Port: 8080"
echo "  - 로그: logs/api-server.log"
echo ""

# 3. React 프론트엔드 시작 (백그라운드)
echo "[3/3] React 프론트엔드 시작 중..."
cd frontend
if [ ! -d "node_modules" ]; then
    echo "📦 npm 패키지 설치 중..."
    npm install
fi
npm run dev > ../logs/frontend.log 2>&1 &
FRONTEND_PID=$!
echo $FRONTEND_PID > ../.pids/frontend.pid
cd ..
echo "✅ React 프론트엔드 시작 중... (PID: $FRONTEND_PID)"
echo "  - Port: 3000"
echo "  - 로그: logs/frontend.log"
echo ""

# 대기 시간
echo "⏳ 서비스 시작 대기 중... (30초)"
sleep 30

echo ""
echo "===================================="
echo "✅ 모든 서비스가 시작되었습니다!"
echo "===================================="
echo ""
echo "📍 서비스 접속 정보:"
echo "  - React UI:  http://localhost:3000"
echo "  - API:       http://localhost:8080/api/health"
echo "  - MySQL:     localhost:3306"
echo "  - Milvus:    localhost:19530"
echo ""
echo "📋 PID 파일:"
echo "  - API Server: .pids/api-server.pid"
echo "  - Frontend:   .pids/frontend.pid"
echo ""
echo "🛑 종료하려면: ./stop-all.sh"
echo ""
