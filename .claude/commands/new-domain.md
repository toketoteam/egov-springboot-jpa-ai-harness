---
description: Scaffold a new JPA domain (Entity+Repository+Service+ServiceImpl+Controller+Test) following this project's conventions
---

Read CLAUDE.md first for this project's entity/repository/service conventions before doing anything else.

Create a new domain described by: "$ARGUMENTS"
(format: `<DomainName> <field:type> <field:type> ...`, e.g. `Board title:String content:String writer:AdminUser`)

Follow the `notice` domain (`src/main/java/com/study/notice/`) as the exact reference pattern:

1. **Entity** in `<domain>/entity/`: `@Entity @Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)`, extends `BaseTimeEntity`, a single `@Builder` all-args constructor (not class-level `@Builder`), an explicit `update(...)` method instead of setters. Any Boolean field must be null-coalesced to `false` in the constructor body the way `SystemNotice` does — Builder ignores field defaults.
2. **Repository** extending `JpaRepository<Entity, Long>` with at least one method-name query and one JPQL query using the null-conditional dynamic pattern (`:param IS NULL OR ...`).
3. **DTO** request/response classes in `<domain>/dto/`.
4. **Service** interface + `service/Impl/<Domain>ServiceImpl`: `@RequiredArgsConstructor`, class-level `@Transactional(readOnly = true)`, write methods override with their own `@Transactional`.
5. **Controller** in `<domain>/web/`: `@RestController @RequiredArgsConstructor @RequestMapping("/api/<domains>")` with list (Pageable), detail, create, update, delete endpoints.
6. **Test** under `src/test/java/com/study/`: `@SpringBootTest(webEnvironment = NONE) @Transactional`, AssertJ, Korean-named test methods covering at least the method-name query, create+update-via-dirty-checking (no explicit `save()` on update), and the JPQL query.

Add matching `schema.sql`/`data.sql` entries (table + a few sample rows) in the same style as `system_notice`/`admin_users` so the new tests have fixed data to assert against.

Finish by running `./mvnw -q test` and report pass/fail.
