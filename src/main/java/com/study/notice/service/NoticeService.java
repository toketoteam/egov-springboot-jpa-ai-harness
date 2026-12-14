package com.study.notice.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.study.notice.dto.NoticeRequest;
import com.study.notice.dto.NoticeResponse;
import com.study.notice.entity.listview.NoticeListView;

public interface NoticeService {
    Page<NoticeResponse> list(Pageable pageable);
    NoticeResponse detail(Long id);
    Long create(NoticeRequest request);
    void update(Long id, NoticeRequest request);
    void delete(Long id);
    List<NoticeResponse> search(String keyword, String type);
    Page<NoticeListView> searchNoticeList(String keyword, LocalDate startDate, LocalDate endDate, Pageable pageable);
}
