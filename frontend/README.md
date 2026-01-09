# 📘 SSAFY Online Judge

> 백준 문제를 웹 IDE에서 풀고, 문제 풀이 기록과 AI 기반 코드 피드백을 제공하는 온라인 저지 서비스

---

## 📌 프로젝트 소개

**SSAFY Online Judge**는 백준(BOJ) 문제를 웹 IDE 환경에서 풀이하고, 문제별 메모 및 풀이 이력을 관리하며,
AI를 활용해 문제 해설과 코드 개선 피드백을 받을 수 있는 웹 서비스입니다.

사용자는 문제 풀이부터 복습, 코딩 테스트 대비까지 하나의 웹 환경에서 수행할 수 있습니다.

---

## 🎯 프로젝트 목적

- 웹 기반 문제 풀이 환경 제공
- 문제 풀이 이력과 코딩 테스트 관리
- AI를 활용한 코드 분석 및 피드백 제공

---

## 🛠 주요 기능

### 1️⃣ 회원 관리
- JWT 토큰 기반 로그인 및 인증
- 사용자 인증 정보를 활용한 개인화된 서비스 제공

### 2️⃣ 대시보드
- 사용자가 풀이한 문제 목록 조회
- 응시한 코딩 테스트 이력 확인
- 학습 진행 상황 요약 제공

### 3️⃣ 문제 및 코딩 테스트 생성
- 문제 번호 입력을 통한 문제 생성
- 난이도 및 알고리즘 조건 기반 문제 생성
- 여러 문제를 묶어 코딩 테스트 구성 가능

### 4️⃣ 코드 노트
- 문제를 사이드바로 확인하며 코드 작성
- 온라인 컴파일 및 실행 지원
- 문제별 메모 작성 기능 제공

### 5️⃣ AI 코딩 도우미
- 문제 정보와 사용자 코드를 기반으로 AI 질의 가능
- 제공 기능
  - 문제 해설
  - 코드 개선 방향 제안
  - 리팩토링 포인트 안내

### 6️⃣ 모의 코딩 테스트
- 제한 시간 내 문제 풀이 환경 제공
- 실제 코딩 테스트와 유사한 인터페이스 제공

---

## 🧱 패키지 구조

```text
src
 └─ mvc
    ├─ common        # 공통 유틸 및 상수
    ├─ config        # 전역 설정
    ├─ controller    # REST API Controller
    ├─ domain        # Domain(Entity)
    ├─ dto           # Request / Response DTO
    ├─ exception     # 예외 및 예외 처리
    ├─ mapper        # MyBatis Mapper
    ├─ service       # 비즈니스 로직
    │
    └─ security
       ├─ auth
       │  ├─ controller
       │  ├─ domain
       │  ├─ dto
       │  ├─ mapper
       │  ├─ service
       │  └─ token
       ├─ config     # Spring Security 설정
       └─ jwt        # JWT 생성 및 검증
```

---

## 🏗️ 기술 스택

### Backend
- Java 17
- Spring Boot
- Spring Security
- JWT
- MyBatis

### Frontend
- Vue.js

### Database
- MySQL

### Infra & Tools
- AWS EC2
- Maven
- Git / GitHub

### AI
- 생성형 AI 기반 문제 해설 및 코드 개선

---

## 🔐 인증 구조

- 로그인 성공 시 JWT 토큰 발급
- Access Token 기반 인증 처리
- Security Filter에서 토큰 검증
- 사용자별 API 접근 제어

---

