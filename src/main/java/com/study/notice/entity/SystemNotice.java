package com.study.notice.entity;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.study.admin.entity.AdminUser;
import com.study.common.entity.BaseTimeEntity;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA 가 SELECT 결과를 담을 빈 생성자
@Table(name = "system_notice")
public class SystemNotice extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT
    @Column(name = "notice_id")
    private Long id;

    @Column(nullable = false)
    private String title;                                 // 컬럼 title (name 생략 = 필드명)

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_important")
    private Boolean isImportant = false;

    @Column(name = "notice_type")
    private String noticeType;

    @Column(name = "view_count", updatable = false)       // JPA UPDATE 문에서 제외 → 별도 쿼리로 +1
    private int viewCount;

    @ManyToOne(fetch = FetchType.LAZY)                    // 공지 N : 관리자 1, 실제 사용할 때 SELECT
    @JoinColumn(name = "created_by", nullable = false)    // FK 컬럼
    private AdminUser createdBy;

    @Builder
    public SystemNotice(String title, String content, LocalDate startDate, LocalDate endDate,
                        Boolean isImportant, String noticeType, AdminUser createdBy) {
        this.title = title;
        this.content = content;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isImportant = isImportant != null ? isImportant : false;   // Builder 는 필드 기본값을 무시함
        this.noticeType = noticeType;
        this.createdBy = createdBy;
    }

    // setter 대신 "수정 전용 통로". @Transactional 안에서 부르면 변경 감지로 UPDATE 가 나감
    public void update(String title, String content, LocalDate startDate, LocalDate endDate,
                       Boolean isImportant, String noticeType) {
        this.title = title;
        this.content = content;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isImportant = isImportant != null ? isImportant : false;
        this.noticeType = noticeType;
    }
}
