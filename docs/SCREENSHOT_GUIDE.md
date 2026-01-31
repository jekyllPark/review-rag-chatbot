# 📸 스크린샷 가이드

GitHub README에 사용할 스크린샷을 캡처하는 가이드입니다.

## 📁 디렉토리 구조

```
docs/
└── images/
    ├── main-screen.png          # 메인 화면
    ├── product-question.png     # 제품 질문 응답
    ├── out-of-scope.png         # OUT_OF_SCOPE 처리
    ├── attu-ui.png              # Milvus 관리 UI
    └── responsive.png           # 반응형 디자인
```

## 🎯 캡처해야 할 스크린샷

### 1. 메인 화면 (main-screen.png)

**접속**: http://localhost:3000

**캡처 내용**:
- 채팅 인터페이스 초기 화면
- "🐾 BOLD_PAWS" 헤더
- "무엇을 도와드릴까요?" 메시지
- "리뷰 관련 질문을 해보세요" 서브타이틀
- 입력창

**추천 크기**: 1200 x 800 (데스크톱 뷰)

---

### 2. 제품 질문 응답 (product-question.png)

**질문**: "배송은 빠른가요?"

**캡처 내용**:
- 사용자 질문 말풍선 (우측, 보라색)
- 🐶 아바타 + AI 답변 말풍선 (좌측, 흰색)
- 하단에 "상품 product-XXX 보기" 버튼 (1~3개)
- 버튼은 보라색 테두리, 호버 시 보라색 배경

**예시 시나리오**:
1. 질문 입력: "배송은 빠른가요?"
2. 응답 표시 대기
3. 답변 + 상품 리다이렉트 버튼이 표시되면 캡처

---

### 3. OUT_OF_SCOPE 처리 (out-of-scope.png)

**질문**: "안녕하세요"

**캡처 내용**:
- 사용자 질문: "안녕하세요"
- 🐶 아바타 + AI 답변: "죄송합니다. 리뷰 데이터에서..."
- 추천 질문 버튼 3개:
  - "배송은 빠른가요?"
  - "품질은 어떤가요?"
  - "가성비는 좋은가요?"

**예시 시나리오**:
1. 질문 입력: "안녕하세요"
2. OUT_OF_SCOPE 응답 + 추천 질문 버튼 표시
3. 캡처

---

### 4. Milvus 관리 UI - Attu (attu-ui.png)

**접속**: http://localhost:8000

**캡처 내용**:
- Attu 로그인 화면 또는 메인 대시보드
- Collections 목록에서 `review_chunks` 선택
- 임베딩 데이터 확인 화면
- 벡터 개수, 차원(768) 등 표시

**캡처 순서**:
1. http://localhost:8000 접속
2. Milvus 연결:
   - Host: localhost
   - Port: 19530
3. Connect 클릭
4. Collections → review_chunks 선택
5. 데이터 테이블 화면 캡처

---

### 5. 반응형 디자인 (responsive.png)

**캡처 내용**:
- 모바일, 태블릿, 데스크톱 3가지 뷰를 하나의 이미지로 합성
- 각 디바이스 크기에서 UI가 적절히 조정되는 모습

**캡처 방법**:

#### Option 1: 브라우저 DevTools 사용
1. Chrome DevTools 열기 (F12)
2. Device Toolbar 활성화 (Ctrl+Shift+M)
3. 각 디바이스 크기로 변경하며 캡처:
   - **Mobile**: 375px (iPhone SE)
   - **Tablet**: 768px (iPad)
   - **Desktop**: 1200px

#### Option 2: 온라인 도구 사용
- https://www.responsively.app/
- https://www.browserstack.com/responsive

---

## 🎨 캡처 팁

### 권장 도구

**Windows**:
- Snipping Tool (Win + Shift + S)
- ShareX
- Greenshot

**Mac**:
- 스크린샷 (Cmd + Shift + 4)
- CleanShot X

### 캡처 설정

- **포맷**: PNG (투명 배경 지원)
- **품질**: 최고화질
- **크기**: 1200px ~ 1920px (가로)
- **압축**: TinyPNG (https://tinypng.com/) 사용 권장

### 주의사항

1. **민감 정보 제거**:
   - API Key 노출 확인
   - 개인 정보 마스킹

2. **일관성 유지**:
   - 동일한 브라우저 사용
   - 동일한 확대/축소 비율 (100%)

3. **가독성**:
   - 텍스트가 선명하게 보이도록
   - 적절한 대비 확인

---

## 📝 스크린샷 추가 방법

### 1. 이미지 저장

캡처한 스크린샷을 `docs/images/` 디렉토리에 저장:

```bash
docs/images/main-screen.png
docs/images/product-question.png
docs/images/out-of-scope.png
docs/images/attu-ui.png
docs/images/responsive.png
```

### 2. Git에 추가

```bash
git add docs/images/*.png
git commit -m "docs: 프로젝트 스크린샷 추가"
```

### 3. README.md 확인

README.md의 스크린샷 섹션에서 이미지가 정상적으로 표시되는지 확인:

```markdown
![Main Screen](docs/images/main-screen.png)
```

GitHub에 push 후 웹에서 확인하는 것을 권장합니다.

---

## 🌈 선택사항: 추가 스크린샷

### 특정 리뷰 ID 질문 (specific-id.png)

**질문**: "review-00000001 어때?"

**캡처 내용**:
- 특정 리뷰 ID를 언급한 질문
- 리뷰 내용 설명
- 상품 리다이렉트 버튼 **없음**

---

### 로딩 상태 (loading-state.png)

**캡처 내용**:
- 질문 전송 후 로딩 중
- 🐶 아바타 + 타이핑 인디케이터 (점 3개 애니메이션)

**캡처 타이밍**:
- 질문 전송 직후, 응답 받기 전

---

## ✅ 체크리스트

스크린샷 추가 전 확인사항:

- [ ] 모든 서비스 실행 중 (Docker, API, Frontend)
- [ ] 샘플 데이터 또는 실제 데이터 존재
- [ ] 임베딩 완료 (Milvus에 데이터 있음)
- [ ] 브라우저 확대/축소 100%
- [ ] API Key 등 민감 정보 노출 확인
- [ ] 이미지 파일명 정확히 매칭
- [ ] PNG 포맷, 적절한 해상도
- [ ] 캡처 영역 깔끔하게 정리

---

## 🎬 GIF 애니메이션 (선택)

더 동적인 시연을 원한다면 GIF 추가 가능:

### 추천 도구
- **Windows**: ScreenToGif
- **Mac**: LICEcap, Gifox
- **온라인**: CloudApp, Loom

### 예시 시나리오
1. 질문 입력 → 로딩 → 답변 표시 전체 과정
2. 추천 질문 클릭 → 자동 질문 전송

**파일**: `docs/images/demo.gif`

---

완료되면 GitHub에서 멋진 프로젝트 README를 확인하세요! 🎉
