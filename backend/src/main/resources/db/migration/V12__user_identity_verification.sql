ALTER TABLE users
    ADD COLUMN verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' AFTER is_enabled,
    ADD COLUMN verification_info VARCHAR(500) NULL AFTER verification_status,
    ADD COLUMN verification_reject_reason VARCHAR(500) NULL AFTER verification_info,
    ADD COLUMN verification_submitted_at DATETIME NULL AFTER verification_reject_reason,
    ADD COLUMN verification_reviewed_at DATETIME NULL AFTER verification_submitted_at;

CREATE INDEX idx_users_verification_status ON users (verification_status);

-- Existing accounts are treated as already verified to avoid blocking current users.
UPDATE users
SET verification_status = 'APPROVED',
    verification_submitted_at = COALESCE(registered_at, CURRENT_TIMESTAMP),
    verification_reviewed_at = COALESCE(updated_at, CURRENT_TIMESTAMP),
    verification_reject_reason = NULL
WHERE verification_status = 'PENDING';
