# StockBoard

국내 주식, 미국 주식, 암호화폐 보유 현황을 한 화면에서 보는 개인 투자 대시보드입니다.
증권사·거래소마다 흩어진 시세를 하나의 API로 모으고, 평가금액·손익·비중을 계산합니다.

> 🚧 개발 중입니다. 진행 상황은 아래 [로드맵](#로드맵)에서 확인할 수 있습니다.

## 아키텍처

```mermaid
flowchart LR
    FE["Next.js<br/>대시보드"] -- REST --> API

    subgraph API["Spring Boot 4 API · Java 25"]
        direction TB
        SNAP["snapshot<br/>일별 자산 스냅샷"] --> PF["portfolio<br/>보유 종목 · 손익 계산"]
        PF --> MD["marketdata<br/>시세 포트 + 캐시 · 레이트 리밋"]
    end

    PF --> DB[("PostgreSQL")]
    MD --> KIS["한국투자증권<br/>KIS Open API"]
    MD --> UPBIT["업비트<br/>Open API"]
```

시세 공급자는 `MarketDataProvider` 인터페이스(포트) 뒤에 어댑터로 붙습니다.
공급자가 바뀌어도 포트폴리오 계산 코드는 바뀌지 않습니다. → [ADR-0002](docs/adr/0002-market-data-through-backend.md)

## 기술 스택

| 영역 | 기술 | 선택 이유 |
| --- | --- | --- |
| 언어 | Java 25 (LTS) | record · sealed interface · 패턴 매칭으로 도메인 모델을 간결하게 |
| 프레임워크 | Spring Boot 4.1 | 3.x OSS 지원 종료, 모듈화된 4.x 기반 |
| 동시성 | Virtual Threads | 여러 시세 API를 동시에 호출하는 I/O 대기 작업에 적합 |
| 데이터 | PostgreSQL 18, Spring Data JPA, Flyway | 스키마를 SQL 파일로 버전 관리 |
| 회복성 | Caffeine, Resilience4j | 외부 API 호출 한도 준수, 장애 시 캐시 폴백 |
| 테스트 | JUnit 5, Testcontainers, WireMock | 실제 DB와 가짜 외부 API로 통합 테스트 |
| 프론트엔드 | Next.js, TypeScript, Tailwind, shadcn/ui | 백엔드 OpenAPI 스펙에서 타입 자동 생성 |
| 인프라 | Docker Compose, GitHub Actions | 로컬과 CI에서 같은 환경 |

## 로드맵

- [x] **M0** 프로젝트 셋업 · 모노레포 · CI
- [x] **M1** 보유 종목 CRUD (JPA, Flyway, Testcontainers)
- [ ] **M2** 시세 연동 (업비트 → KIS, 캐시, 레이트 리밋)
- [ ] **M3** 포트폴리오 요약 (평가금액 · 손익 · 비중) + 대시보드 화면
- [ ] **M4** 인증 (Spring Security, 데모 계정)
- [ ] **M5** 자산 추이 (일별 스냅샷 스케줄러)
- [ ] **M6** 배포

## 로컬 실행

**요구 사항**: JDK 25, Docker

```bash
cp .env.example .env          # 값 채우기
./gradlew :backend:bootRun
```

`bootRun` 시 Spring Boot가 `docker-compose.yml`의 PostgreSQL을 자동으로 띄웁니다.
헬스 체크: http://localhost:8080/actuator/health

## API

| 메서드 | 경로 | 설명 |
| --- | --- | --- |
| `GET` | `/api/holdings` | 보유 종목 목록 |
| `GET` | `/api/holdings/{id}` | 보유 종목 조회 |
| `POST` | `/api/holdings` | 보유 종목 등록 (`201` + `Location`) |
| `PUT` | `/api/holdings/{id}` | 이름 · 수량 · 평균 단가 수정 |
| `DELETE` | `/api/holdings/{id}` | 보유 종목 삭제 (`204`) |

오류는 [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457) 형식(`application/problem+json`)으로 응답합니다.

## 프로젝트 구조

```
stockboard/
├── backend/          Spring Boot API (package-by-feature)
├── frontend/         Next.js 대시보드
├── docs/adr/         설계 결정 기록
└── docker-compose.yml
```

## 설계 결정 기록 (ADR)

| 번호 | 결정 |
| --- | --- |
| [0001](docs/adr/0001-monorepo-and-package-by-feature.md) | 모노레포 + 기능별 패키지 구조 |
| [0002](docs/adr/0002-market-data-through-backend.md) | 시세는 백엔드를 거쳐 포트·어댑터로 조회 |
| [0003](docs/adr/0003-schema-by-flyway-and-real-db-tests.md) | 스키마는 Flyway, 테스트는 실제 PostgreSQL |

## 개발 방식

AI(Claude)와 협업해 개발합니다. 요구사항 정의 → 설계 → 구현 → 독립 리뷰 순서로 진행하고,
주요 설계 판단은 ADR로 남겨 직접 검토·결정합니다.

## 참고

투자 판단을 돕는 개인용 조회 도구이며, 주문이나 매매 추천 기능은 없습니다.
공개 데모는 가상 데이터를 사용합니다.
