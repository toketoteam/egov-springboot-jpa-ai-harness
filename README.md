# eGovFrame-pattern Spring Boot + JPA practice project — with a Claude Code AI-coding harness

전자정부프레임워크 Spring Boot 2.7, javax, JPA, MariaDB, Lombok 스택상 업무 효율화를 높이기 위한 워크플로 데모 ver.

## Why this exists

공공기관 SI 실무에서 자주 활용되는 레거시 MyBatis 매퍼의 JPA 전환, 목록 화면용 동적검색+페이징 기능 추가 같은 작업의 반복 발생에 대해,
Claude Code 커스텀 명령 + 훅을 통해 효율화를 위함.

## What's actually in here

- **`CLAUDE.md`** — 해당 코드베이스의 실제 컨벤션(엔티티 Builder+update 패턴, 4단계 쿼리 티어, 서비스/테스트 규칙,
  자주 걸리는 함정)을 문서화. Claude Code가 새 코드를 짤 때 따라야 할 기준점을 제시
- **`.claude/commands/`**
  - `/new-domain` — 새 도메인 하나(Entity~Test)를 기존 `notice` 도메인과 동일한 패턴으로 스캐폴딩
  - `/add-search` — 네이티브쿼리 + countQuery + 페이징 목록 검색 기능을 기존 도메인에 추가
  - `/mybatis-to-jpa` — 붙여넣은 레거시 MyBatis 매퍼를 적절한 JPA 쿼리 티어로 변환하고 테스트까지 생성
  - `/verify` — 전체 테스트 실행 + Lazy loading/null-safety 등 이 프로젝트에서 자주 터지는 버그 패턴 기준 셀프 리뷰
  - `/diff-check` — 새 도메인을 `notice` 레퍼런스 패턴과 레이어별 비교, 다른 점만 짧은 표로 리포트 (읽기전용, 테스트 미실행)
- **`.claude/hooks/`**
  - `compile-check.sh` — `src/main`의 `.java` 파일을 고치고 저장할 때마다 자동 컴파일 체크, 실패 즉시 에러 return (PostToolUse)
  - `mode-feedback.sh` — 프롬프트 맨 앞 `[검토]`/`[일임]` 태그 감지, 태그별로 다른 작업 지시를 자동 주입 (UserPromptSubmit)
  - `require-devlog.sh` — src/main 변경됐는데 DEV_LOG.md 기록이 없으면 종료 차단 (Stop)
- **`DEV_LOG.md`** — 모듈 단위 변경 기록: 한줄 설명 / 쓴 패턴 티어 / 주변 코드와의 차이 여부. 통으로 맡겨도 매번 새 방식으로
  구현되는 걸 막기 위한 체크포인트

## Why these choices

- 반복적인 보일러플레이트 작업의 타이핑량 절감
- 레거시 MyBatis → JPA 전환시 SQL을 보고 적절한 JPA 티어를 선택하도록 하여, 판단 기준을 커맨드에 명시함으로써 전환 품질이 일정 수준을 유지토록함.
- 컴파일 체크 훅으로 사람의 흔한 실수인 오타, import 누락을 즉시 수정
- 작업 지시마다 "검토할지/맡길지"를 매번 설명하는 대신 태그 하나로 고정 → 같은 지시는 항상 같은 방식으로 처리됨
- 통일성 유지가 핵심이라, AI가 알아서 새 방식을 만들어내지 않도록 DEV_LOG + /diff-check로 기존 패턴과의 차이를 매번 드러냄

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
