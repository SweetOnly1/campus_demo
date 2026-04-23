ALTER TABLE users
    MODIFY COLUMN student_no VARCHAR(32) NULL,
    MODIFY COLUMN email VARCHAR(128) NULL,
    MODIFY COLUMN password_hash VARCHAR(255) NOT NULL,
    ADD COLUMN phone_number VARCHAR(20) NULL AFTER user_id,
    ADD COLUMN user_role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' AFTER full_name,
    ADD COLUMN registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP AFTER user_role;

UPDATE users
SET registered_at = created_at
WHERE registered_at IS NULL;

CREATE UNIQUE INDEX uq_users_phone_number ON users (phone_number);
CREATE INDEX idx_users_role ON users (user_role);
CREATE INDEX idx_users_registered_at ON users (registered_at);

ALTER TABLE users
    ADD CONSTRAINT chk_users_identity CHECK (phone_number IS NOT NULL OR student_no IS NOT NULL);

CREATE TABLE revoked_tokens (
    revoked_token_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token_jti VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    token_expires_at DATETIME NOT NULL,
    revoked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_revoked_tokens_expire (token_expires_at),
    CONSTRAINT fk_revoked_tokens_user FOREIGN KEY (user_id) REFERENCES users (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
