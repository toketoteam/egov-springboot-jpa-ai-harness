DROP TABLE IF EXISTS system_notice;
DROP TABLE IF EXISTS admin_users;

CREATE TABLE admin_users (
    user_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    name        VARCHAR(50)  NOT NULL
);

CREATE TABLE system_notice (
    notice_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    content       TEXT         NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE,
    is_important  TINYINT(1)   DEFAULT 0,
    notice_type   VARCHAR(32),
    view_count    INT          DEFAULT 0,
    created_by    BIGINT       NOT NULL,
    created_at    TIMESTAMP,
    updated_at    TIMESTAMP,
    CONSTRAINT fk_notice_admin FOREIGN KEY (created_by) REFERENCES admin_users (user_id)
);
