-- =====================================================
-- 舒尔特方格训练应用 - 数据库初始化脚本
-- 数据库: MySQL 8.0
-- =====================================================

CREATE DATABASE IF NOT EXISTS schulte_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE schulte_db;

-- =====================================================
-- 用户表
-- =====================================================
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `password` VARCHAR(255) DEFAULT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `open_id` VARCHAR(100) DEFAULT NULL COMMENT '微信/抖音等平台openId',
    `platform` VARCHAR(20) DEFAULT 'web' COMMENT '注册平台: web/weixin/douyin/kuaishou/alipay/jd',
    `remember_me` TINYINT DEFAULT 0 COMMENT '记住我: 0-否, 1-是',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_open_id` (`open_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 训练成绩表
-- =====================================================
CREATE TABLE IF NOT EXISTS `scores` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `grid_size` INT NOT NULL COMMENT '方格大小: 3/4/5/6/7/8',
    `content_type` VARCHAR(10) DEFAULT 'number' COMMENT '内容类型: number-数字, letter-字母',
    `order_type` VARCHAR(10) DEFAULT 'asc' COMMENT '顺序要求: asc-递增, desc-递减',
    `time_used` BIGINT NOT NULL COMMENT '用时(毫秒)',
    `is_completed` TINYINT DEFAULT 1 COMMENT '是否完成: 0-未完成, 1-已完成',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_grid_size` (`grid_size`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练成绩表';

-- =====================================================
-- 第三方账号绑定表
-- =====================================================
CREATE TABLE IF NOT EXISTS `account_bindings` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '绑定ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `platform` VARCHAR(20) NOT NULL COMMENT '平台: google/weixin/phone',
    `platform_account` VARCHAR(100) NOT NULL COMMENT '平台账号标识',
    `platform_nickname` VARCHAR(50) DEFAULT NULL COMMENT '平台昵称',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_platform_account` (`platform`, `platform_account`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方账号绑定表';

-- =====================================================
-- 用户设置表
-- =====================================================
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
