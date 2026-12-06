# ADR-0003: 스키마는 Flyway, 테스트는 실제 PostgreSQL

- 상태: 채택
- 날짜: 2026-12-06

## 배경

JPA는 `ddl-auto`로 엔티티에서 테이블을 만들 수 있고, 테스트는 H2 메모리 DB로 빠르게 돌릴 수 있다.
둘 다 편하지만 운영 DB와 어긋나는 지점을 숨긴다.

## 결정

1. 스키마는 `db/migration/V{n}__*.sql` Flyway 마이그레이션으로만 바꾼다. JPA는 `ddl-auto: validate`로 엔티티와 테이블이 맞는지만 검사한다.
2. 불변 조건은 코드와 DB 양쪽에 둔다. 예: 수량 > 0은 Bean Validation, 엔티티, `CHECK` 제약에 모두 있다. 종목 중복은 서비스 사전 검사 + 유니크 제약.
3. 통합 테스트는 Testcontainers로 운영과 같은 `postgres:18-alpine`을 띄워 실행한다.
4. 통합 테스트에 `@Transactional` 롤백을 쓰지 않고, 매 테스트 전에 테이블을 비운다.

## 근거

- `ddl-auto: update`는 컬럼 이름 변경·삭제를 못 하고 변경 이력이 남지 않는다. SQL 파일은 리뷰할 수 있고 Git에 이력이 남는다.
- H2는 PostgreSQL과 SQL 방언, 타입(`TIMESTAMPTZ`, `NUMERIC`), 제약 동작이 다르다.
- 동시 요청에서는 애플리케이션 사전 검사가 둘 다 통과할 수 있다. 유니크 제약이 최종 방어선이다.
- 롤백 테스트는 flush가 일어나지 않아 DB 제약과 `@PreUpdate`가 검증되지 않는다.

## 결과

- 테스트 실행에 Docker가 필요하다 (로컬: Colima 또는 Docker Desktop, CI: GitHub Actions 기본 제공).
- 통합 테스트가 단위 테스트보다 느리므로, 계산 로직은 단위 테스트로 따로 검증한다.
