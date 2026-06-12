SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS notice_db DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE notice_db;
CREATE TABLE IF NOT EXISTS `notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `publisher_id` BIGINT,
    `publisher_name` VARCHAR(50),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO notice (title, content, publisher_id, publisher_name, create_time) VALUES
('系统公告-图书管理系统正式上线', '欢迎使用图书管理系统！本系统提供图书借阅、归还、检索等功能。', 1, 'admin', '2026-06-01 08:00:00'),
('通知-新书上架', '本月新增12本图书，涵盖计算机、文学、历史、自然科学等多个类别。', 1, 'admin', '2026-06-05 14:00:00'),
('提醒-借阅规则说明', '每位读者最多同时借阅5本图书，借阅期限为30天，到期可续借一次。', 1, 'admin', '2026-06-03 10:00:00');