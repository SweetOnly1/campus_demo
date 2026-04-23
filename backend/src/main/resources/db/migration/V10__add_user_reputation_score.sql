SET @reputation_column_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'reputation_score'
);

SET @alter_users_add_reputation = IF(
    @reputation_column_exists = 0,
    'ALTER TABLE users ADD COLUMN reputation_score INT NOT NULL DEFAULT 100 AFTER is_enabled',
    'SELECT 1'
);

PREPARE stmt_add_reputation FROM @alter_users_add_reputation;
EXECUTE stmt_add_reputation;
DEALLOCATE PREPARE stmt_add_reputation;

UPDATE users
SET reputation_score = 100
WHERE reputation_score IS NULL;
