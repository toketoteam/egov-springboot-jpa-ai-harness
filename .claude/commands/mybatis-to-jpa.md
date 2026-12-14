---
description: Convert a pasted legacy MyBatis mapper method (XML or annotation-based) into the equivalent Spring Data JPA repository method + test, in this project's style
---

Legacy MyBatis mapper to convert:
$ARGUMENTS

(If nothing usable was passed as an argument, ask me to paste the `<select>`/`<update>`/`<delete>` block, or the
`@Select`-style annotated method, before continuing — do not guess at SQL that wasn't shown.)

Steps:

1. Identify what the SQL actually does: which table(s), which filter conditions (including any applied
   conditionally via `<if test="...">`), sort order, and whether it returns a list, a single row, a count, or
   performs a write.
2. Pick the right JPA tier per CLAUDE.md's repository conventions:
   - Simple equality/comparison on indexed fields → method-name query
   - Conditions referencing entity fields, including dynamic `<if>` blocks → JPQL with the null-conditional
     pattern (`:param IS NULL OR ...`)
   - Joins across tables, or SQL that doesn't map cleanly onto entity relationships → native query (plus
     `countQuery` and a ListView projection if it's a paginated list)
   - UPDATE/DELETE → `@Modifying(clearAutomatically = true)`
3. Add the new repository method next to the existing ones in the matching domain's repository interface, with a
   short comment noting which legacy mapper method it replaces.
4. Add one test proving the converted query returns the same result shape as the original for at least two input
   cases (with and without the optional filter).
5. Call out explicitly anything the conversion changes in behavior (e.g. MyBatis `resultMap` nesting vs JPA lazy
   loading, N+1 differences) — do not silently paper over a semantic difference.

Run `./mvnw -q test` and report the result.
