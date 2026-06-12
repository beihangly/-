SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS book_db DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE book_db;
CREATE TABLE IF NOT EXISTS `category` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `description` VARCHAR(200) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `isbn` VARCHAR(20) NOT NULL,
    `title` VARCHAR(200) NOT NULL,
    `author` VARCHAR(100) NOT NULL,
    `publisher` VARCHAR(100) DEFAULT NULL,
    `category_id` INT DEFAULT NULL,
    `stock` INT NOT NULL DEFAULT 0,
    `total` INT NOT NULL DEFAULT 0,
    `cover` VARCHAR(500) DEFAULT NULL,
    `description` TEXT DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_isbn` (`isbn`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_title` (`title`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO `category` (`name`, `description`) VALUES
('计算机科学', '计算机编程、软件开发相关'),
('文学小说', '小说、散文、诗歌等'),
('历史地理', '历史、地理、文化类'),
('自然科学', '数学、物理、化学等'),
('社会科学', '经济、管理、心理等');
INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `category_id`, `stock`, `total`, `description`) VALUES
('978-7-111-58914-3', 'Java核心技术 卷I', 'Cay S. Horstmann', '机械工业出版社', 1, 5, 5, 'Java经典入门书籍'),
('978-7-115-48479-5', 'Spring实战 第5版', 'Craig Walls', '人民邮电出版社', 1, 3, 3, 'Spring框架权威指南'),
('978-7-302-49063-6', '算法导论 第3版', 'Thomas H. Cormen', '清华大学出版社', 1, 4, 4, '计算机算法领域的经典教材'),
('978-7-02-000220-7', '红楼梦', '曹雪芹', '人民文学出版社', 2, 10, 10, '中国古典四大名著之首'),
('978-7-02-007127-2', '活着', '余华', '作家出版社', 2, 7, 7, '讲述了一个人一生的故事'),
('978-7-5442-5399-2', '百年孤独', '加西亚·马尔克斯', '南海出版公司', 2, 5, 5, '魔幻现实主义文学的代表作'),
('978-7-5086-9269-3', '人类简史', '尤瓦尔·赫拉利', '中信出版社', 3, 5, 5, '从十万年前到二十一世纪的人类发展史'),
('978-7-5097-3648-1', '万历十五年', '黄仁宇', '中华书局', 3, 4, 4, '以独特的视角解读明朝历史'),
('978-7-5354-5815-1', '时间简史', '霍金', '湖南科学技术出版社', 4, 5, 5, '关于宇宙本性的最前沿知识'),
('978-7-300-23713-1', '经济学原理 第7版', '曼昆', '北京大学出版社', 5, 5, 5, '全球最受欢迎的经济学入门教材'),
('978-7-5086-7308-0', '三体', '刘慈欣', '重庆出版社', 2, 8, 8, '中国科幻文学的里程碑之作'),
('978-7-111-40734-4', '数据库系统概念', 'Abraham Silberschatz', '机械工业出版社', 1, 3, 3, '数据库领域的经典教材');