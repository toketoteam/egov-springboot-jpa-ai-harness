package com.study.notice.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.study.notice.dto.NoticeRequest;
import com.study.notice.dto.NoticeResponse;
import com.study.notice.entity.listview.NoticeListView;
import com.study.notice.service.NoticeService;

import lombok.RequiredArgsConstructor;

// @RestController = @Controller + 모든 메서드 @ResponseBody (JSP/템플릿 대신 JSON 으로 응답)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping                       // GET /api/notices?page=0&size=2&sort=id,desc
    public Page<NoticeResponse> list(Pageable pageable) {
        return noticeService.list(pageable);
    }

    @GetMapping("/{id}")              // GET /api/notices/1   ({id} = URL 경로의 값)
    public NoticeResponse detail(@PathVariable Long id) {
        return noticeService.detail(id);
    }

    @GetMapping("/search")            // GET /api/notices/search?keyword=점검&type=SYSTEM
    public List<NoticeResponse> search(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String type) {
        return noticeService.search(keyword, type);
    }

    // [추가 기능] GET /api/notices/list?page=0&keyword=점검&startDate=2026-11-01&endDate=2026-11-30
    @GetMapping("/list")
    public Page<NoticeListView> searchList(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        // @DateTimeFormat 없으면 "2026-11-01" 글자를 LocalDate 로 못 바꿔서 400 Bad Request
        return noticeService.searchNoticeList(keyword, startDate, endDate, PageRequest.of(page, 2));
    }

    @PostMapping                      // POST  JSON 본문 → NoticeRequest
    public Long create(@RequestBody NoticeRequest request) {
        return noticeService.create(request);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @RequestBody NoticeRequest request) {
        noticeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        noticeService.delete(id);
    }
}
