# 🚀 GitHub 배포 가이드

프로젝트를 GitHub에 올리고 공개하는 방법입니다.

## 📋 배포 전 체크리스트

### 1. 민감 정보 확인

- [ ] `.env` 파일이 `.gitignore`에 포함되어 있는지 확인
- [ ] API Key가 코드에 하드코딩되지 않았는지 확인
- [ ] `.env.example` 파일 생성 (실제 값 제외)

```bash
# .env.example 내용
GEMINI_API_KEY=your-api-key-here
MYSQL_ROOT_PASSWORD=rootpassword
MYSQL_USER=rag_user
MYSQL_PASSWORD=ragpassword
```

### 2. 불필요한 파일 제외

`.gitignore` 확인:
```bash
# .gitignore에 포함되어야 할 항목
.env
*.log
build/
target/
node_modules/
.idea/
.vscode/
*.class
*.jar
!gradle/wrapper/gradle-wrapper.jar
```

### 3. 문서 정리

- [ ] README.md 작성 완료
- [ ] RUNBOOK.md 업데이트
- [ ] 스크린샷 추가 (docs/images/)
- [ ] LICENSE 파일 추가 (선택)

---

## 🔧 GitHub 저장소 생성

### 1. GitHub에서 새 저장소 생성

1. https://github.com/new 접속
2. Repository name: `rag-review-qa` (또는 원하는 이름)
3. Description: "🐾 RAG 기반 리뷰 QA 시스템 - Milvus + Gemini"
4. Public/Private 선택
5. **"Initialize this repository with:"** 모두 체크 해제
6. Create repository 클릭

### 2. 로컬 Git 초기화 (처음인 경우)

```bash
# 현재 디렉토리 확인
cd C:\Users\parkj\IdeaProjects\rag

# Git 초기화 (이미 되어있다면 생략)
git init

# 기본 브랜치 설정
git branch -M main
```

---

## 📤 코드 업로드

### 1. 스테이징 및 커밋

```bash
# 모든 파일 추가 (.gitignore에 포함된 파일은 자동 제외)
git add .

# 커밋
git commit -m "feat: BOLD_PAWS RAG 리뷰 QA 시스템 초기 커밋

- RAG 파이프라인 구현 (Gemini + Milvus)
- 질문 분류 시스템 (인사말/일반대화/제품질문)
- 유동적 상품 추천 (1~3개)
- 반응형 React UI
- Hexagonal Architecture
- Docker Compose 환경
"
```

### 2. 원격 저장소 연결

```bash
# GitHub 저장소 URL을 YOUR_USERNAME과 YOUR_REPO로 변경
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git

# 연결 확인
git remote -v
```

### 3. Push

```bash
# main 브랜치로 push
git push -u origin main
```

---

## 📸 스크린샷 추가

### 1. 스크린샷 캡처

[SCREENSHOT_GUIDE.md](./SCREENSHOT_GUIDE.md) 참고하여 캡처:

- main-screen.png
- product-question.png
- out-of-scope.png
- attu-ui.png
- responsive.png

### 2. 이미지 저장

```bash
# docs/images/ 디렉토리에 저장
docs/images/main-screen.png
docs/images/product-question.png
# ... 등
```

### 3. Git에 추가 및 Push

```bash
git add docs/images/*.png
git commit -m "docs: 프로젝트 스크린샷 추가"
git push
```

---

## 🏷️ 태그 및 릴리스 (선택)

### 버전 태그 생성

```bash
# v1.0.0 태그 생성
git tag -a v1.0.0 -m "Release v1.0.0

주요 기능:
- RAG 파이프라인 (Gemini + Milvus)
- 질문 분류 시스템
- 유동적 상품 추천
- 반응형 UI
"

# 태그 push
git push origin v1.0.0
```

### GitHub Release 생성

1. GitHub 저장소 → Releases → Create a new release
2. Tag: v1.0.0 선택
3. Release title: `BOLD_PAWS v1.0.0`
4. 설명 작성:

```markdown
## 🎉 첫 번째 릴리스

### 주요 기능
- 🎯 RAG 파이프라인 (Retrieval-Augmented Generation)
- 🤖 지능형 질문 분류 (GREETING/GENERAL/PRODUCT_REVIEW)
- ⚡ Milvus 벡터 검색 (768차원)
- 📱 반응형 UI (모바일/태블릿/데스크톱)

### 기술 스택
- Java 17 + Spring Boot 3.2
- React 18 + TypeScript
- Milvus 2.3.4
- Google Gemini (text-embedding-004, gemini-2.5-flash)

### 실행 방법
README.md 참고
```

5. Publish release 클릭

---

## 📝 README 배지 추가 (선택)

README.md 상단에 배지 추가:

```markdown
![GitHub stars](https://img.shields.io/github/stars/YOUR_USERNAME/YOUR_REPO?style=social)
![GitHub forks](https://img.shields.io/github/forks/YOUR_USERNAME/YOUR_REPO?style=social)
![GitHub issues](https://img.shields.io/github/issues/YOUR_USERNAME/YOUR_REPO)
![GitHub license](https://img.shields.io/github/license/YOUR_USERNAME/YOUR_REPO)
```

---

## 🌟 GitHub 저장소 설정

### About 섹션 설정

1. GitHub 저장소 → Settings → General
2. About 섹션 Edit 클릭
3. Description: "🐾 RAG 기반 스마트 리뷰 QA 시스템"
4. Website: (배포 URL 있으면)
5. Topics 추가:
   - `rag`
   - `llm`
   - `milvus`
   - `vector-database`
   - `gemini`
   - `spring-boot`
   - `react`
   - `chatbot`

### Repository 설정

1. **Features**:
   - ✅ Issues (이슈 추적)
   - ✅ Projects (프로젝트 관리)
   - ✅ Wiki (선택)

2. **Branch Protection** (선택):
   - Settings → Branches → Add rule
   - Branch name pattern: `main`
   - Require pull request reviews before merging

---

## 📊 GitHub Actions (선택)

CI/CD 파이프라인 추가:

### .github/workflows/ci.yml

```yaml
name: CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
    - uses: actions/checkout@v3

    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'

    - name: Grant execute permission for gradlew
      run: chmod +x gradlew

    - name: Build with Gradle
      run: ./gradlew build

    - name: Run tests
      run: ./gradlew test
```

---

## ✅ 최종 체크리스트

배포 전 마지막 확인:

- [ ] `.env` 파일이 Git에 추가되지 않았는지 확인
- [ ] `.env.example` 파일 존재
- [ ] README.md 완성
- [ ] 스크린샷 추가
- [ ] LICENSE 파일 추가 (MIT, Apache 등)
- [ ] .gitignore 확인
- [ ] 테스트 실행 및 통과
- [ ] 모든 문서 링크 정상 작동
- [ ] 커밋 메시지 정리
- [ ] GitHub 저장소 About 섹션 설정

---

## 🎯 다음 단계

1. **README 개선**:
   - 실제 스크린샷 추가
   - 데모 영상 추가 (선택)
   - 배지 추가

2. **문서 확장**:
   - API 문서 (Swagger/OpenAPI)
   - 아키텍처 다이어그램 상세화
   - 기여 가이드 (CONTRIBUTING.md)

3. **커뮤니티**:
   - Issue templates 추가
   - PR templates 추가
   - CODE_OF_CONDUCT.md

4. **배포**:
   - Docker Hub에 이미지 배포
   - 클라우드 배포 (AWS, GCP, Azure)
   - 데모 사이트 운영

---

## 📞 문제 해결

### Git Push 실패

```bash
# 충돌 해결
git pull origin main --rebase
git push origin main
```

### 대용량 파일 오류

```bash
# Git LFS 사용
git lfs install
git lfs track "*.png"
git add .gitattributes
```

### 커밋 메시지 수정

```bash
# 마지막 커밋 메시지 수정
git commit --amend -m "새로운 커밋 메시지"

# Force push (주의!)
git push --force origin main
```

---

축하합니다! 🎉 프로젝트가 GitHub에 성공적으로 배포되었습니다!
