ALTER TABLE users
    ADD COLUMN is_enabled TINYINT(1) NOT NULL DEFAULT 1 AFTER user_role;

CREATE INDEX idx_users_enabled ON users (is_enabled);

CREATE TABLE reports (
    report_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_user_id BIGINT NOT NULL,
    reported_user_id BIGINT NULL,
    reported_item_id BIGINT NULL,
    report_reason VARCHAR(1000) NOT NULL,
    report_status VARCHAR(20) NOT NULL DEFAULT 'UNRESOLVED',
    resolution_note VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at DATETIME NULL,
    CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_user_id) REFERENCES users (user_id),
    CONSTRAINT fk_reports_reported_user FOREIGN KEY (reported_user_id) REFERENCES users (user_id),
    CONSTRAINT fk_reports_reported_item FOREIGN KEY (reported_item_id) REFERENCES items (item_id),
    INDEX idx_reports_status_created (report_status, created_at),
    INDEX idx_reports_reporter_created (reporter_user_id, created_at),
    INDEX idx_reports_item_created (reported_item_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE activities (
    activity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    activity_description VARCHAR(2000) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    teacher_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_activities_teacher FOREIGN KEY (teacher_id) REFERENCES users (user_id),
    INDEX idx_activities_teacher_created (teacher_id, created_at),
    INDEX idx_activities_dates (start_date, end_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE activity_items (
    activity_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    PRIMARY KEY (activity_id, item_id),
    CONSTRAINT fk_activity_items_activity FOREIGN KEY (activity_id) REFERENCES activities (activity_id) ON DELETE CASCADE,
    CONSTRAINT fk_activity_items_item FOREIGN KEY (item_id) REFERENCES items (item_id),
    INDEX idx_activity_items_item (item_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
