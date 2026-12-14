# jpastudy — eGovFrame 혼재 환경 Spring Boot/JPA 실무 패턴 연습 프로젝트

실제 공공 SI/SM 현장에서 흔한 "전자정부프레임워크 기반 + Spring Boot 2.7(javax) + JPA, MyBatis 잔재 혼재" 스택을
재현한 개인 연습 프로젝트입니다. 회사 코드/업무 로직은 전혀 들어있지 않고, 구조와 패턴만 동일합니다.

## 스택
- Spring Boot 2.7.18 (javax 네임스페이스, Jakarta 전환 이전 세대 — eGovFrame 4.3 계열과 동일한 세대)
- Java 17, Spring Data JPA + Hibernate 5, Lombok
- DB: H2를 MariaDB 호환 모드로 사용 (`MODE=MariaDB`), `ddl-auto: none` — 테이블은 JPA가 아니라 `schema.sql`이 만듦
- 실행/테스트: `./mvnw spring-boot:run`, `./mvnw test`

## 패키지 구조 (도메인별 수직 분리)
```
com.study.<domain>/
  entity/            @Entity 클래스, listview/ 하위에 조회 전용 projection
  repository/         JpaRepository 상속 인터페이스
  dto/                Request/Response
  service/            인터페이스
  service/Impl/       구현체
  web/                @RestController
```

## Entity 컨벤션
- `@Entity @Getter @NoArgsConstructor(access = AccessLevel.PROTECTED) @Table(name = "...")`
- 생성자는 클래스 레벨이 아니라 **`@Builder`를 붙인 전체 필드 생성자 1개**로 노출 (`SystemNotice` 참고)
- Builder는 필드 기본값을 무시하므로, Boolean 플래그는 생성자 본문에서 `값 != null ? 값 : false`로 직접 보정
- setter 금지. 수정은 `update(...)` 메서드로만 — `@Transactional` 메서드 안에서 호출하면 변경 감지로 UPDATE가 나감 (명시적 `save()` 불필요)
- 생성/수정 시각은 직접 넣지 말고 `BaseTimeEntity`를 상속 + 메인 클래스에 `@EnableJpaAuditing`

## Repository 컨벤션 — 4단계 쿼리 티어
상황에 맞는 티어를 고를 것, 무조건 JPQL/네이티브로 가지 말 것:
1. **메서드 이름 쿼리** — 단순 equality/비교 (`findByIsImportant`, `findByStartDateLessThanEqualAnd...`)
2. **JPQL 동적 조건** — 선택적 필터가 여러 개 섞인 검색: `(:keyword IS NULL OR n.title LIKE CONCAT('%', :keyword, '%'))` 패턴으로 null이면 조건 자체가 사라지게
3. **네이티브 쿼리** — 조인이 필요하거나 엔티티 관계로 못 푸는 SQL
4. **네이티브 + `countQuery` + ListView projection** — 조인+동적조건+페이징이 전부 섞인 "목록 화면" 쿼리. `searchNoticeList`가 레퍼런스.
   - UPDATE/DELETE는 `@Modifying(clearAutomatically = true)` 필수

## Service 컨벤션
- 인터페이스 + `Impl` 서브패키지 분리
- 클래스 레벨 `@Transactional(readOnly = true)`, 쓰기 메서드만 개별적으로 `@Transactional` 재선언
- 생성자 주입은 `@RequiredArgsConstructor` (필드는 전부 `private final`)
- 빈 문자열 검색어는 서비스 레이어에서 `null`로 치환 후 레포지토리에 넘김 (`keyword.isBlank()` 체크)

## Controller 컨벤션
- `@RestController @RequiredArgsConstructor @RequestMapping("/api/<domains>")`
- 목록은 `Pageable` 바인딩, 날짜 범위 검색은 `@RequestParam` + **`@DateTimeFormat(pattern = "yyyy-MM-dd")` 필수**
  (없으면 `"2026-11-01"` 문자열을 `LocalDate`로 못 바꿔서 400)

## 테스트 컨벤션
- `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)` + 클래스 레벨 `@Transactional` (끝나면 자동 롤백)
- AssertJ (`assertThat`), 테스트 메서드명은 한글로 시나리오를 그대로 서술
- `schema.sql`/`data.sql`에 테스트가 기대하는 고정 데이터를 심어두고, 그 값에 맞춰 단언

## 실전에서 자주 걸리는 함정 (CLAUDE.md에 박아둔 이유)
- LAZY 연관관계(`@ManyToOne` 등)는 응답 DTO를 트랜잭션 안에서 먼저 만들 것. 캐시를 비우는 쿼리(`clearAutomatically=true`)를
  먼저 실행하면 엔티티가 준영속 상태가 되어 `getXxx()` 호출 시 `LazyInitializationException`
- Builder는 필드 기본값을 안 쓰므로 Boolean 플래그 null 보정을 빼먹지 말 것
- 동적 검색 조건에서 `:param IS NULL OR ...` 가드를 빼먹으면 "빈 값으로 검색 = 전체 결과 0건" 버그가 남

## 작업 모드 (프롬프트 맨 앞에 태그)
요청 맨 앞에 아래 태그를 붙이면 그에 맞는 피드백 방식이 자동으로 적용됨 (UserPromptSubmit 훅이 매번 주입):

- `[검토]` — 한 번에 구현하지 말고, 건드릴 파일/쓸 패턴을 먼저 요약해서 제시하고 승인 기다린 뒤 진행
- `[일임]` — 중간에 안 묻고 끝까지 구현, 판단 지점은 알아서 정하고 이유만 DEV_LOG에 남김
- (태그 없음, 기본값) — 구현 후 DEV_LOG.md에 기록 + 답변 끝에 3~5줄 요약

세 모드 전부 공통: **src/main이 바뀌었는데 DEV_LOG.md가 같이 안 바뀌면 Stop 훅이 막는다** (`require-devlog.sh`).
깜빡하고 로그 안 남기는 걸 방지하는 용도이지, 사람이 매번 챙겨야 하는 게 아님.

## DEV_LOG.md — 모듈 단위 변경 기록
새 모듈/기능 추가·변경 시 `DEV_LOG.md` 맨 아래에 항목 추가. 형식은 그 파일 상단에 있음 — 핵심은
"무슨 모듈인지 / 한줄 설명 / 쓴 패턴 티어 / 주변 코드와 다른 점이 있는지"를 빠르게 훑을 수 있게 남기는 것.
"주변 코드와 다른 점"은 빼먹지 말 것 — 같은 성격의 기능인데 매번 새로운 방식으로 구현되는 걸 막기 위한 항목.

## /diff-check — 통일성 빠른 확인
새 도메인을 `notice` 레퍼런스 패턴과 레이어별로 비교해서 **다른 점만** 짧은 표로 보여주는 읽기 전용 명령.
테스트는 안 돌림 — `/verify`보다 가볍게, "이번에도 기존 패턴대로 갔는지"만 빨리 확인하고 싶을 때 사용.

## 이 프로젝트의 목적
AI 코딩 도구(Claude Code)를 실무 패턴에 맞춰 반복 작업(신규 도메인 스캐폴딩, 레거시 MyBatis→JPA 전환, 검색 기능 추가)에
활용하는 워크플로를 구축하고 검증하는 용도. `.claude/commands/`의 커스텀 명령, `.claude/hooks/`의 컴파일 체크·작업모드·
DEV_LOG 강제 훅이 그 워크플로의 실체.
