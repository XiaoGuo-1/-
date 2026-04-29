-- =====================================================
-- 数据库迁移脚本（在已有数据库上运行，不会丢失数据）
-- =====================================================

USE schulte_db;

-- 1. 用户表新增字段
ALTER TABLE `users`
    ADD COLUMN IF NOT EXISTS `password` VARCHAR(255) DEFAULT NULL COMMENT '密码' AFTER `phone`,
    ADD COLUMN IF NOT EXISTS `open_id` VARCHAR(100) DEFAULT NULL COMMENT '平台openId' AFTER `avatar`,
    ADD COLUMN IF NOT EXISTS `platform` VARCHAR(20) DEFAULT 'web' COMMENT '注册平台' AFTER `open_id`,
    ADD COLUMN IF NOT EXISTS `remember_me` TINYINT DEFAULT 0 COMMENT '记住我' AFTER `platform`;

-- 添加 open_id 索引
SET @hasIdx = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = 'schulte_db' AND TABLE_NAME = 'users' AND INDEX_NAME = 'idx_open_id');
SET @sql = IF(@hasIdx = 0, 'CREATE INDEX idx_open_id ON users(`open_id`)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 成绩表新增字段
ALTER TABLE `scores`
    ADD COLUMN IF NOT EXISTS `content_type` VARCHAR(10) DEFAULT 'number' COMMENT '内容类型' AFTER `grid_size`,
    ADD COLUMN IF NOT EXISTS `order_type` VARCHAR(10) DEFAULT 'asc' COMMENT '顺序要求' AFTER `content_type`,
    ADD COLUMN IF NOT EXISTS `is_completed` TINYINT DEFAULT 1 COMMENT '是否完成' AFTER `time_used`;

-- 更新已有记录的默认值
UPDATE `scores` SET `content_type` = 'number' WHERE `content_type` IS NULL;
UPDATE `scores` SET `order_type` = 'asc' WHERE `order_type` IS NULL;
UPDATE `scores` SET `is_completed` = 1 WHERE `is_completed` IS NULL;

-- 添加 grid_size 索引
SET @hasIdx2 = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = 'schulte_db' AND TABLE_NAME = 'scores' AND INDEX_NAME = 'idx_grid_size');
SET @sql2 = IF(@hasIdx2 = 0, 'CREATE INDEX idx_grid_size ON scores(`grid_size`)', 'SELECT 1');
PREPARE stmt FROM @sql2;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 创建第三方账号绑定表
CREATE TABLE IF NOT EXISTS `account_bindings` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '绑定ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `platform` VARCHAR(20) NOT NULL COMMENT '平台',
    `platform_account` VARCHAR(100) NOT NULL COMMENT '平台账号标识',
    `platform_nickname` VARCHAR(50) DEFAULT NULL COMMENT '平台昵称',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_platform_account` (`platform`, `platform_account`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方账号绑定表';

-- 4. 创建用户设置表
CREATE TABLE IF NOT EXISTS `user_settings` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设置ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `setting_key` VARCHAR(50) NOT NULL COMMENT '设置键',
    `setting_value` VARCHAR(255) DEFAULT NULL COMMENT '设置值',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_setting` (`user_id`, `setting_key`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设置表';

SELECT '数据库迁移完成!' AS result;
