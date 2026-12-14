package com.study.notice.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.study.notice.entity.SystemNotice;

import lombok.Getter;

// 서비스 → 화면으로 나가는 값. entity 를 그대로 내보내지 않는 이유:
//  ① LAZY 연관(createdBy)을 트랜잭션 밖에서 건드리면 에러  ② 필요 없는 필드 노출
@Getter
public class NoticeResponse {
    private final Long id;
    private final String title;
    private final String content;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final Boolean isImportant;
    private final String noticeType;
    private final int viewCount;
    private final String writerName;
    private final LocalDateTime createdAt;

    public NoticeResponse(SystemNotice n) {
        this.id = n.getId();
        this.title = n.getTitle();
        this.content = n.getContent();
        this.startDate = n.getStartDate();
        this.endDate = n.getEndDate();
        this.isImportant = n.getIsImportant();
        this.noticeType = n.getNoticeType();
        this.viewCount = n.getViewCount();
        this.writerName = n.getCreatedBy().getName();   // ← 이 순간 admin_users SELECT (LAZY)
        this.createdAt = n.getCreatedAt();
    }
}
