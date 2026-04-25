CREATE TABLE activity_donations (
    donation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    student_user_id BIGINT NOT NULL,
    donation_item_name VARCHAR(150) NOT NULL,
    donation_description VARCHAR(1000) NOT NULL,
    contact_info VARCHAR(120) NULL,
    donation_status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_activity_donations_activity FOREIGN KEY (activity_id) REFERENCES activities (activity_id) ON DELETE CASCADE,
    CONSTRAINT fk_activity_donations_student FOREIGN KEY (student_user_id) REFERENCES users (user_id),
    INDEX idx_activity_donations_activity_time (activity_id, submitted_at),
    INDEX idx_activity_donations_student_time (student_user_id, submitted_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- password hash for: demo123456
SET @demo_password_hash = '$2a$10$YQmQWrQp/0XZ4DwdNaW0ceA55MNBxY6U4K5j8mLrXU/KfIm2OUi6W';

INSERT INTO users (
    login_account,
    phone_number,
    student_no,
    full_name,
    user_role,
    is_enabled,
    password_hash,
    registered_at,
    updated_at
)
SELECT
    'teacher_demo',
    NULL,
    'T2026001',
    '演示老师',
    'TEACHER',
    1,
    @demo_password_hash,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE login_account = 'teacher_demo'
);

INSERT INTO users (
    login_account,
    phone_number,
    student_no,
    full_name,
    user_role,
    is_enabled,
    password_hash,
    registered_at,
    updated_at
)
SELECT
    'student_demo',
    NULL,
    'S2026001',
    '演示学生',
    'STUDENT',
    1,
    @demo_password_hash,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE login_account = 'student_demo'
);

INSERT INTO items (
    donor_id,
    item_name,
    category,
    item_description,
    image_url,
    pickup_location,
    item_status,
    approval_status,
    created_at,
    updated_at
)
SELECT
    u.user_id,
    '全新水彩套装',
    '学习用品',
    '演示数据：学生捐赠的一套水彩笔和颜料盒。',
    NULL,
    '图书馆一楼服务台',
    'AVAILABLE',
    'APPROVED',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM users u
WHERE u.login_account = 'student_demo'
  AND NOT EXISTS (
      SELECT 1 FROM items WHERE item_name = '全新水彩套装'
  );

INSERT INTO activities (
    title,
    activity_description,
    start_date,
    end_date,
    teacher_id,
    created_at,
    updated_at
)
SELECT
    '春季爱心相赠活动',
    '面向全校同学征集学习用品和生活用品，由老师统一收集发放给困难同学。',
    DATE_SUB(CURDATE(), INTERVAL 1 DAY),
    DATE_ADD(CURDATE(), INTERVAL 30 DAY),
    t.user_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM users t
WHERE t.login_account = 'teacher_demo'
  AND NOT EXISTS (
      SELECT 1 FROM activities WHERE title = '春季爱心相赠活动'
  );

INSERT INTO activity_donations (
    activity_id,
    student_user_id,
    donation_item_name,
    donation_description,
    contact_info,
    donation_status,
    submitted_at,
    updated_at
)
SELECT
    a.activity_id,
    s.user_id,
    '高数教材与笔记',
    '可长期提供，内容完整，适合大一同学。',
    '学生宿舍 3 栋 201',
    'SUBMITTED',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM activities a
JOIN users s ON s.login_account = 'student_demo'
WHERE a.title = '春季爱心相赠活动'
  AND NOT EXISTS (
      SELECT 1
      FROM activity_donations d
      WHERE d.activity_id = a.activity_id
        AND d.student_user_id = s.user_id
        AND d.donation_item_name = '高数教材与笔记'
  );
