-- =====================================================
-- book_db 数据库初始化脚本
-- =====================================================

CREATE DATABASE IF NOT EXISTS book_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE book_db;

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 图书表
CREATE TABLE IF NOT EXISTS `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID',
    `isbn` VARCHAR(20) NOT NULL COMMENT 'ISBN',
    `title` VARCHAR(200) NOT NULL COMMENT '书名',
    `author` VARCHAR(100) NOT NULL COMMENT '作者',
    `publisher` VARCHAR(100) DEFAULT NULL COMMENT '出版社',
    `category_id` INT DEFAULT NULL COMMENT '分类ID',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '当前库存',
    `total` INT NOT NULL DEFAULT 0 COMMENT '总数量',
    `cover` VARCHAR(500) DEFAULT NULL COMMENT '封面URL',
    `description` TEXT DEFAULT NULL COMMENT '简介',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_isbn` (`isbn`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_title` (`title`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 默认分类
INSERT INTO `category` (`name`, `description`) VALUES
('计算机科学', '计算机编程、软件开发相关'),
('文学小说', '小说、散文、诗歌等'),
('历史地理', '历史、地理、文化类'),
('自然科学', '数学、物理、化学等'),
('社会科学', '经济、管理、心理等');
