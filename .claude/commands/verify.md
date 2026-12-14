---
description: Run the full test suite and flag lazy-loading / null-safety smells in the current diff before a PR
---

1. Run `./mvnw -q test` and report pass/fail, listing any failing test names.
2. Run `git diff --stat` (and `git diff --cached --stat` if anything is staged) to see what changed.
3. For each changed Java file under `src/main`, check against CLAUDE.md's known gotchas:
   - Any `@ManyToOne`/`@OneToMany` field accessed outside an active transaction (risk of
     `LazyInitializationException`) — flag the exact file:line.
   - Any new dynamic JPQL/native query missing the `:param IS NULL OR ...` null-guard for an optional filter.
   - Any `@RequestParam` of type `LocalDate`/`LocalDateTime` missing `@DateTimeFormat`.
   - Any entity `update()`-style method or Builder constructor that forgets to null-coalesce a Boolean flag the
     way `SystemNotice` does.
4. Summarize as a short checklist — ✅ clear / ⚠️ needs a look — with file:line for each ⚠️. Do not rewrite the
   code yourself unless asked; this command is a pre-PR review, not an auto-fix.
