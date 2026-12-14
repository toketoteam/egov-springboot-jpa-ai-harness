package com.study;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import com.study.notice.dto.NoticeRequest;
import com.study.notice.dto.NoticeResponse;
import com.study.notice.entity.SystemNotice;
import com.study.notice.entity.listview.NoticeListView;
import com.study.notice.repository.SystemNoticeRepository;
import com.study.notice.service.NoticeService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional   // 테스트 끝나면 자동 롤백
class JpaStudyTest {

    @Autowired SystemNoticeRepository repo;
    @Autowired NoticeService service;

    @Test
    void 메서드이름쿼리() {
        List<SystemNotice> important = repo.findByIsImportant(true);
        assertThat(important).hasSize(2);

        Page<SystemNotice> page = repo.findByTitleContaining("점검", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);

        List<SystemNotice> active = repo.findByStartDateLessThanEqualAndEndDateGreaterThanEqual(
                LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5));
        assertThat(active).extracting(SystemNotice::getTitle).containsExactly("서버 점검 안내");
    }

    @Test
    void JPQL과_네이티브() {
        assertThat(repo.search("점검", null)).hasSize(2);
        assertThat(repo.search(null, "NOTICE")).hasSize(2);
        assertThat(repo.search(null, null)).hasSize(4);
        assertThat(repo.findOpenEnded()).hasSize(2);
        assertThat(repo.findInPeriod(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))).hasSize(2);
    }

    @Test
    void 등록_수정_변경감지() {
        NoticeRequest req = new NoticeRequest();
        req.setTitle("새 공지");
        req.setContent("내용");
        req.setStartDate(LocalDate.of(2026, 12, 2));
        req.setNoticeType("NOTICE");
        req.setAdminId(1L);
        Long id = service.create(req);

        req.setTitle("고친 제목");
        service.update(id, req);          // save() 없이 UPDATE
        repo.flush();

        SystemNotice saved = repo.findById(id).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("고친 제목");
        assertThat(saved.getIsImportant()).isFalse();
        assertThat(saved.getCreatedAt()).isNotNull();   // Auditing
    }

    @Test
    void 상세_조회수_퀴즈() {
        NoticeResponse first = service.detail(1L);
        assertThat(first.getViewCount()).isEqualTo(0);                    // 화면엔 0
        assertThat(repo.findById(1L).orElseThrow().getViewCount()).isEqualTo(1);   // DB 는 1
        assertThat(first.getWriterName()).isEqualTo("관리자");
    }

    @Test
    void 추가기능_검색목록() {
        Page<NoticeListView> all = service.searchNoticeList(null, null, null, PageRequest.of(0, 2));
        assertThat(all.getTotalElements()).isEqualTo(4);   // countQuery
        assertThat(all.getTotalPages()).isEqualTo(2);
        assertThat(all.getContent()).hasSize(2);
        assertThat(all.getContent().get(0).getWriterName()).isEqualTo("직원");   // 조인 값, id desc → 4번 글

        assertThat(service.searchNoticeList("   ", null, null, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(4); // 빈칸 → 전체
        assertThat(service.searchNoticeList("점검", null, null, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(2);

        Page<NoticeListView> dec = service.searchNoticeList(null,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3), PageRequest.of(0, 10));
        assertThat(dec.getContent()).extracting(NoticeListView::getTitle)
                .containsExactly("신규 기능 안내", "긴급 점검 완료");   // 12/03 16:45 도 포함 (LocalTime.MAX)

        assertThat(service.searchNoticeList("점검", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                PageRequest.of(0, 10)).getTotalElements()).isEqualTo(1);
    }
}
