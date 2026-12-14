---
description: Quickly compare a domain's structure against the reference `notice` domain and report only the deviations — no test run, read-only
---

Target domain: "$ARGUMENTS"

Compare the target domain's Entity, Repository, Service/Impl, Controller, and Test against the `notice` domain
(this project's reference pattern) layer by layer. Report ONLY deviations — do not pad the output with things
that already match, just write "일치" for a layer with no deviation and move on:

- **Entity**: constructor/Builder shape, `PROTECTED` no-arg constructor, `update()` vs setters, Boolean
  null-coalescing, `BaseTimeEntity` inheritance
- **Repository**: cases where `notice` would use a different query tier for an equivalent situation, missing
  null-guards on a dynamic condition (`:param IS NULL OR ...`)
- **Service**: `@Transactional` placement, constructor injection style, blank-keyword handling
- **Controller**: `@RequestMapping`/method shape, a date `@RequestParam` missing `@DateTimeFormat`
- **Test**: assertion style, Korean-scenario-name convention

Output as a short table: `layer | notice 방식 | 이 도메인 방식 | 판단`. If something in the target domain is
actually a genuine improvement over the reference pattern (not just a difference), say so explicitly instead of
flagging it as a defect to fix.

This is read-only — do not modify any file as part of this command.
