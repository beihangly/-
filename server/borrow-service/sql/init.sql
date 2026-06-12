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