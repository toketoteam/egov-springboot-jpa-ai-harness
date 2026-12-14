INSERT INTO admin_users (username, name) VALUES ('admin', '관리자');
INSERT INTO admin_users (username, name) VALUES ('staff', '직원');

INSERT INTO system_notice (title, content, start_date, end_date, is_important, notice_type, view_count, created_by, created_at, updated_at)
VALUES ('서버 점검 안내', '12/10 02:00~04:00 점검', '2026-12-01', '2026-12-10', 1, 'SYSTEM', 0, 1, '2026-11-20 09:00:00', '2026-11-20 09:00:00');
INSERT INTO system_notice (title, content, start_date, end_date, is_important, notice_type, view_count, created_by, created_at, updated_at)
VALUES ('연말 휴무 안내', '12/31 휴무', '2026-12-15', '2026-12-31', 0, 'NOTICE', 0, 1, '2026-11-25 14:30:00', '2026-11-25 14:30:00');
INSERT INTO system_notice (title, content, start_date, end_date, is_important, notice_type, view_count, created_by, created_at, updated_at)
VALUES ('긴급 점검 완료', 'DB 점검 완료', '2026-11-20', NULL, 1, 'SYSTEM', 0, 2, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO system_notice (title, content, start_date, end_date, is_important, notice_type, view_count, created_by, created_at, updated_at)
VALUES ('신규 기능 안내', '엑셀 다운로드 추가', '2026-11-25', NULL, 0, 'NOTICE', 0, 2, '2026-12-03 16:45:00', '2026-12-03 16:45:00');
