package com.study.notice.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 화면/요청 → 서비스로 들어오는 값 (entity 를 직접 받지 않음)
@Getter
@Setter
@NoArgsConstructor
public class NoticeRequest {
    private String title;
    private String content;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isImportant;
    private String noticeType;
    private Long adminId;          // 작성자 PK. 실무에선 로그인 세션에서 꺼냄
}
