# eGovFrame-pattern Spring Boot + JPA practice project — with a Claude Code AI-coding harness

공공기관 SI/SM 현장에서 흔히 만나는 스택(전자정부프레임워크 세대의 Spring Boot 2.7, javax, JPA, MariaDB, Lombok)을
재현한 개인 학습 프로젝트이자, 그 스택에서 반복되는 작업을 Claude Code로 자동화하기 위해 실제로 구축하고 검증한
워크플로(하네스) 데모입니다.

## Why this exists

공공기관 SI/SM 현장에서는 신규 도메인 추가(Entity+Repository+Service+Controller+Test), 레거시 MyBatis 매퍼의
JPA 전환, 목록 화면용 동적검색+페이징 기능 추가 같은 작업이 반복적으로 발생합니다. 이 프로젝트는 그 반복 작업을
Claude Code 커스텀 명령 + 훅으로 다듬어, "패턴은 유지하면서 반복 타이핑은 줄이는" 워크플로를 실제로 만들고 검증한
결과물입니다.

## What's actually in here

- **`CLAUDE.md`** — 이 코드베이스의 실제 컨벤션(엔티티 Builder+update 패턴, 4단계 쿼리 티어, 서비스/테스트 규칙,
  자주 걸리는 함정)을 그대로 문서화. Claude Code가 새 코드를 짤 때 따라야 할 기준점입니다.
- **`.claude/commands/`**
  - `/new-domain` — 새 도메인 하나(Entity~Test)를 기존 `notice` 도메인과 동일한 패턴으로 스캐폴딩
  - `/add-search` — 네이티브쿼리 + countQuery + 페이징 목록 검색 기능을 기존 도메인에 추가
  - `/mybatis-to-jpa` — 붙여넣은 레거시 MyBatis 매퍼를 적절한 JPA 쿼리 티어로 변환하고 테스트까지 생성
  - `/verify` — 전체 테스트 실행 + Lazy loading/null-safety 등 이 프로젝트에서 자주 터지는 버그 패턴 기준 셀프 리뷰
- **`.claude/hooks/compile-check.sh`** — `src/main`의 `.java` 파일을 고치고 저장할 때마다 자동으로 컴파일
  체크를 돌려, 실패하면 즉시 에러를 돌려줘서 바로 고치게 만드는 빠른 피드백 루프 (PostToolUse 훅)

## Why these choices

- 매번 "이 패턴대로 짜줘"라고 설명하는 대신 CLAUDE.md에 한 번 박아두면, 신규 도메인/검색기능처럼 반복되는
  보일러플레이트 작업의 타이핑량이 크게 줄어듭니다.
- 레거시 MyBatis → JPA 전환은 실무에서 실제로 자주 맞닥뜨리는 작업인데, "SQL을 보고 적절한 JPA 티어를 고르는"
  판단 기준을 커맨드에 명시해 두면 전환 품질이 들쑥날쑥하지 않습니다.
- 컴파일 체크 훅은 사람이 수동으로 빌드를 돌려보기 전에 가장 흔한 실수(오타, import 누락)를 즉시 잡아줍니다.

## Stack

Spring Boot 2.7.18 (javax) · Java 17 · Spring Data JPA + Hibernate 5 · Lombok · H2 (MariaDB 호환 모드)

## Try it

```
./mvnw test      # 4-tier query pattern, dirty-checking update, paginated search까지 포함한 테스트
./mvnw spring-boot:run
```

## Note

실제 회사 코드/비즈니스 로직은 전혀 포함되어 있지 않은 개인 학습 프로젝트입니다. 구조와 컨벤션만 실무 패턴을
재현했습니다.
