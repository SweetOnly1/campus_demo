SET @has_avatar_col := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'avatar_url'
);

SET @drop_avatar_sql := IF(
    @has_avatar_col > 0,
    'ALTER TABLE users DROP COLUMN avatar_url',
    'SELECT 1'
);

PREPARE stmt_drop_avatar FROM @drop_avatar_sql;
EXECUTE stmt_drop_avatar;
DEALLOCATE PREPARE stmt_drop_avatar;