---
description: Add a paginated native-query search feature (ListView DTO + countQuery) to an existing domain, following the notice.searchNoticeList pattern
---

Target domain: "$ARGUMENTS" (e.g. `notice` or `board`)

Read `SystemNoticeRepository.searchNoticeList`, `NoticeListView`, `NoticeServiceImpl.searchNoticeList`, and
`NoticeController.searchList` first — this is the exact pattern to replicate for the target domain.

Implement:

1. A `<Domain>ListView` projection interface in `<domain>/entity/listview/` with the columns that matter for that
   domain's list screen (join to its owning user/admin entity where relevant).
2. A repository method with `nativeQuery = true` plus a separate `countQuery`, using the null-conditional dynamic
   filter pattern (`(:keyword IS NULL OR ...)`), returning `Page<ListView>`.
3. A service method that converts a blank keyword to `null` before calling the repository (see
   `NoticeServiceImpl.searchNoticeList`'s blank-check), and resolves date-only params to `LocalDateTime`
   start-of-day / end-of-day.
4. A `GET /api/<domains>/list` controller endpoint: `@RequestParam(defaultValue = "0") int page`, optional
   keyword, optional `@DateTimeFormat(pattern = "yyyy-MM-dd")` date range params.
5. Tests covering: no filter (count = all rows), keyword filter, date-range filter, and blank-keyword-treated-as-
   no-filter — mirror `추가기능_검색목록()` in `JpaStudyTest`.

Run `./mvnw -q test` at the end and report pass/fail.
