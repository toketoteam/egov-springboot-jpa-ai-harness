package com.study.notice.entity.listview;

import java.time.LocalDateTime;

// 결과 한 줄 그릇 (회사 PayOrderLogListView 와 같은 방식). 구현 클래스 없음.
// 규칙: get 뒤 이름 = SQL 의 as 별칭
public interface NoticeListView {
    Long getId();                    // n.notice_id    as id
    String getTitle();               // n.title        (별칭 없음 → 컬럼명 그대로)
    String getNoticeType();          // n.notice_type  as noticeType
    Integer getViewCount();          // n.view_count   as viewCount
    String getWriterName();          // a.name         as writerName  ← 조인한 테이블 값
    LocalDateTime getCreatedAt();    // n.created_at   as createdAt
}
