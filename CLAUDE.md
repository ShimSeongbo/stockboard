# StockBoard: Claude 작업 가이드

국내 주식, 미국 주식, 암호화폐를 한 화면에서 보는 개인 투자 대시보드. 포트폴리오 공개용 저장소.

## 구조

- `backend/` Spring Boot 4.1, Java 25, Gradle Kotlin DSL. 기능별 패키지(`portfolio`, `marketdata`, `snapshot`, `common`)
- `frontend/` Next.js + TypeScript (M3부터)
- `docs/adr/` 설계 결정 기록. 새 기술·구조 결정은 ADR로 남긴다

## 코드 규칙

- DTO, 값 객체는 `record`. JPA 엔티티에는 Lombok `@Data` 금지
- 돈 계산은 `BigDecimal`, 통화는 필드로 명시 (KRW, USD 따로 합산, 환율 환산 없음)
- DB 스키마는 Flyway 마이그레이션으로만 변경 (`ddl-auto`는 `validate`)
- 외부 시세 API는 `MarketDataProvider` 포트 뒤의 어댑터로만 호출
- 비밀 값은 환경변수(`.env`)로만. 코드·설정 파일·테스트에 실제 키 금지
- 테스트: DB는 Testcontainers, 외부 API는 WireMock

## Git

- 사용자는 IntelliJ의 Git GUI로 커밋·푸시한다. 커밋은 사용자가 직접 하므로 파일만 준비하고, 커밋 단위와 메시지를 제안한다
- 커밋 메시지: Conventional Commits (`feat(portfolio): ...`, `fix:`, `test:`, `docs:`, `chore:`, `ci:`)
- 마일스톤마다 `feat/m1-holdings` 같은 브랜치 → PR → main 머지

## 코칭 방식

- 사용자는 Java 백엔드 개발자, 오랜만에 코딩하며 최신 스택을 학습 중
- 마일스톤마다: 구조 그림 → 빠른 구현 → "왜 이렇게?" 3~5개 (Spring 예전 방식과 비교) → 면접 질문 1개(답은 선택)
- 계산 로직처럼 손으로 짜볼 가치가 있는 부분은 선택 과제로 남긴다
