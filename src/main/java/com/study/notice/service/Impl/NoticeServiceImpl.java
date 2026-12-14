package com.study.notice.service.Impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.study.admin.entity.AdminUser;
import com.study.admin.repository.AdminUserRepository;
import com.study.notice.dto.NoticeRequest;
import com.study.notice.dto.NoticeResponse;
import com.study.notice.entity.SystemNotice;
import com.study.notice.entity.listview.NoticeListView;
import com.study.notice.repository.SystemNoticeRepository;
import com.study.notice.service.NoticeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor           // final 필드를 받는 생성자 자동 생성 → 스프링이 주입 (= @Resource 대신)
@Transactional(readOnly = true)    // 기본은 읽기 전용. 쓰기 메서드만 @Transactional 다시 붙임
public class NoticeServiceImpl implements NoticeService {

    private final SystemNoticeRepository noticeRepository;
    private final AdminUserRepository adminUserRepository;

    @Override
    public Page<NoticeResponse> list(Pageable pageable) {
        return noticeRepository.findAll(pageable).map(NoticeResponse::new);   // select ... limit + count
    }

    @Override
    @Transactional
    public NoticeResponse detail(Long id) {
        SystemNotice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("공지 없음: " + id));
        NoticeResponse response = new NoticeResponse(notice);   // 응답을 먼저 만든다 (작성자 LAZY 조회 포함)
        noticeRepository.updateViewCount(id);   // UPDATE ... view_count + 1  (clearAutomatically → 1차 캐시 비움)
        return response;                        // 퀴즈: 화면 조회수와 DB 값이 1 차이 나는 이유?
        // ※ 순서를 바꿔 updateViewCount 뒤에 new NoticeResponse(notice) 하면
        //   캐시가 비워져 notice 가 준영속 → getCreatedBy().getName() 에서 LazyInitializationException
    }

    @Override
    @Transactional
    public Long create(NoticeRequest req) {
        AdminUser admin = adminUserRepository.findById(req.getAdminId())
                .orElseThrow(() -> new IllegalArgumentException("관리자 없음: " + req.getAdminId()));
        SystemNotice notice = SystemNotice.builder()
                .title(req.getTitle())
                .content(req.getContent())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .isImportant(req.getIsImportant())
                .noticeType(req.getNoticeType())
                .createdBy(admin)
                .build();
        return noticeRepository.save(notice).getId();   // INSERT
    }

    @Override
    @Transactional
    public void update(Long id, NoticeRequest req) {
        SystemNotice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("공지 없음: " + id));
        notice.update(req.getTitle(), req.getContent(), req.getStartDate(), req.getEndDate(),
                req.getIsImportant(), req.getNoticeType());
        // save() 없음! 메서드가 끝날 때 변경 감지로 UPDATE 가 나감
    }

    @Override
    @Transactional
    public void delete(Long id) {
        noticeRepository.deleteById(id);   // SELECT 후 DELETE (2개)
    }

    @Override
    public List<NoticeResponse> search(String keyword, String type) {
        return noticeRepository.search(keyword, type).stream()
                .map(NoticeResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    public Page<NoticeListView> searchNoticeList(String keyword, LocalDate startDate, LocalDate endDate,
                                                 Pageable pageable) {
        if (keyword != null && keyword.isBlank()) {
            keyword = null;                          // 빈칸 검색 "" → null (조건 무시)
        }
        LocalDateTime startDt = null;
        LocalDateTime endDt = null;
        if (startDate != null && endDate != null) {  // 둘 다 있을 때만 기간 조건
            startDt = startDate.atStartOfDay();      // 2026-12-01 → 2026-12-01T00:00
            endDt = endDate.atTime(LocalTime.MAX);   // 2026-12-03 → 2026-12-03T23:59:59.999999999
        }
        return noticeRepository.searchNoticeList(keyword, startDt, endDt, pageable);
    }
}
