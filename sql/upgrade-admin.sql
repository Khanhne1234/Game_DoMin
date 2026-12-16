-- Sao lưu do_min trước khi nâng cấp. Chạy bằng tài khoản quản trị CSDL.
-- Chọn đúng database nếu chạy trên một bản sao thử nghiệm.
USE do_min;

-- Nếu đã có cột locked từ bản thử, đổi tên để giữ giá trị.
SET @change = CASE
    WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'is_locked')
        THEN 'DO 0'
    WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'locked')
        THEN 'ALTER TABLE users CHANGE COLUMN locked is_locked BOOLEAN NOT NULL DEFAULT FALSE'
    ELSE 'ALTER TABLE users ADD COLUMN is_locked BOOLEAN NOT NULL DEFAULT FALSE'
END;
PREPARE upgrade_step FROM @change;
EXECUTE upgrade_step;
DEALLOCATE PREPARE upgrade_step;

SET @change = IF(EXISTS (SELECT 1 FROM information_schema.COLUMNS
                         WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'role'),
    'DO 0', 'ALTER TABLE users ADD COLUMN `role` ENUM(''PLAYER'',''ADMIN'') NOT NULL DEFAULT ''PLAYER''');
PREPARE upgrade_step FROM @change;
EXECUTE upgrade_step;
DEALLOCATE PREPARE upgrade_step;

SET @change = IF(EXISTS (SELECT 1 FROM information_schema.COLUMNS
                         WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'game_results' AND COLUMN_NAME = 'rank_hidden'),
    'DO 0', 'ALTER TABLE game_results ADD COLUMN rank_hidden BOOLEAN NOT NULL DEFAULT FALSE');
PREPARE upgrade_step FROM @change;
EXECUTE upgrade_step;
DEALLOCATE PREPARE upgrade_step;

SET @change = IF(EXISTS (SELECT 1 FROM information_schema.COLUMNS
                         WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'game_results' AND COLUMN_NAME = 'rank_hidden_reason'),
    'DO 0', 'ALTER TABLE game_results ADD COLUMN rank_hidden_reason VARCHAR(255) DEFAULT NULL');
PREPARE upgrade_step FROM @change;
EXECUTE upgrade_step;
DEALLOCATE PREPARE upgrade_step;
