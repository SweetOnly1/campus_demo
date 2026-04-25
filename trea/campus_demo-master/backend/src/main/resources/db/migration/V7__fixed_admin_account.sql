ALTER TABLE users
    ADD COLUMN login_account VARCHAR(64) NULL AFTER user_id;

CREATE UNIQUE INDEX uq_users_login_account ON users (login_account);

-- Keep exactly one fixed admin account.
UPDATE users
SET user_role = 'STUDENT'
WHERE user_role = 'ADMIN';

-- If an "admin" account already exists by student_no/login_account, normalize it to fixed admin.
UPDATE users
SET login_account = 'admin',
    student_no = 'admin',
    phone_number = NULL,
    full_name = 'System Admin',
    user_role = 'ADMIN',
    is_enabled = 1,
    password_hash = '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy',
    updated_at = CURRENT_TIMESTAMP
WHERE login_account = 'admin' OR student_no = 'admin';

-- If not exists, create fixed admin.
INSERT INTO users (
    login_account,
    student_no,
    phone_number,
    full_name,
    user_role,
    is_enabled,
    password_hash,
    registered_at,
    updated_at
)
SELECT
    'admin',
    'admin',
    NULL,
    'System Admin',
    'ADMIN',
    1,
    '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM users
    WHERE login_account = 'admin' OR student_no = 'admin'
);
