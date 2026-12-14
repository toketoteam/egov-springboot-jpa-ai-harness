package com.study.notice.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.study.notice.entity.SystemNotice;
import com.study.notice.entity.listview.NoticeListView;

// JpaRepository<엔티티, PK타입> 을 상속하면 save/findById/findAll/deleteById/count 가 공짜
public interface SystemNoticeRepository extends JpaRepository<SystemNotice, Long> {

    // ① 메서드 이름 쿼리 ─ 이름 = SQL
    List<SystemNotice> findByIsImportant(Boolean isImportant);
    // WHERE is_important = ?

    List<SystemNotice> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate d1, LocalDate d2);
    // WHERE start_date <= ? AND end_date >= ?

    Page<SystemNotice> findByTitleContaining(String title, Pageable pageable);
    // WHERE title LIKE %?%  + LIMIT  + (자동) COUNT 쿼리

    // ② JPQL ─ 테이블/컬럼이 아니라 "엔티티명/필드명"
    @Query("SELECT n FROM SystemNotice n WHERE n.startDate BETWEEN :from AND :to ORDER BY n.startDate DESC")
    List<SystemNotice> findInPeriod(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // ② JPQL 동적 검색 패턴: 값이 null 이면 그 조건이 사라짐
    @Query("SELECT n FROM SystemNotice n "
         + "WHERE (:keyword IS NULL OR n.title LIKE CONCAT('%', :keyword, '%')) "
         + "AND (:type IS NULL OR n.noticeType = :type) "
         + "ORDER BY n.id DESC")
    List<SystemNotice> search(@Param("keyword") String keyword, @Param("type") String type);

    // ③ 네이티브 ─ 실제 테이블/컬럼, DB SQL 그대로
    @Query(value = "SELECT * FROM system_notice WHERE end_date IS NULL ORDER BY notice_id DESC",
           nativeQuery = true)
    List<SystemNotice> findOpenEnded();

    // UPDATE/DELETE 는 @Modifying 필수. clearAutomatically: 실행 후 1차 캐시 비우기
    @Modifying(clearAutomatically = true)
    @Query("UPDATE SystemNotice n SET n.viewCount = n.viewCount + 1 WHERE n.id = :id")
    int updateViewCount(@Param("id") Long id);

    // ④ [추가 기능] 회사 결제로그와 같은 구조: 네이티브 + 조인 + 동적조건 + 페이징 + countQuery + ListView
    @Query(
        value = """
            select n.notice_id as id, n.title, n.notice_type as noticeType,
                   n.view_count as viewCount, a.name as writerName, n.created_at as createdAt
            from system_notice as n
            left join admin_users as a on n.created_by = a.user_id
            where (:keyword IS NULL OR n.title LIKE CONCAT('%', :keyword, '%'))
              AND ((:startDt IS NULL AND :endDt IS NULL) OR n.created_at BETWEEN :startDt AND :endDt)
            order by n.notice_id desc
            """,
        countQuery = """
            select count(1)
            from system_notice as n
            where (:keyword IS NULL OR n.title LIKE CONCAT('%', :keyword, '%'))
              AND ((:startDt IS NULL AND :endDt IS NULL) OR n.created_at BETWEEN :startDt AND :endDt)
            """,
        nativeQuery = true)
    Page<NoticeListView> searchNoticeList(@Param("keyword") String keyword,
                                          @Param("startDt") LocalDateTime startDt,
                                          @Param("endDt") LocalDateTime endDt,
                                          Pageable pageable);
}
