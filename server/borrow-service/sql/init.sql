SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS borrow_db DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE borrow_db;
CREATE TABLE IF NOT EXISTS `borrow_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `book_id` BIGINT NOT NULL,
    `book_title` VARCHAR(200) NOT NULL,
    `borrow_time` DATETIME NOT NULL,
    `due_time` DATETIME NOT NULL,
    `return_time` DATETIME DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO borrow_record (user_id, book_id, book_title, borrow_time, due_time, return_time, status) VALUES
(1, 1, 'Java核心技术 卷I', '2026-05-01 09:00:00', '2026-05-31 09:00:00', '2026-05-20 14:00:00', 1),
(1, 3, '算法导论 第3版', '2026-05-10 10:00:00', '2026-06-09 10:00:00', NULL, 0),
(1, 5, '活着', '2026-06-01 08:00:00', '2026-07-01 08:00:00', NULL, 0),
(1, 7, '人类简史', '2026-05-25 15:00:00', '2026-06-24 15:00:00', NULL, 0),
(1, 11, '三体', '2026-06-05 09:30:00', '2026-07-05 09:30:00', NULL, 0);