-- TTMS 剧院票务管理系统 数据库初始化脚本
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS ttms DEFAULT CHARACTER SET utf8mb4;
USE ttms;

-- 演出厅表
CREATE TABLE IF NOT EXISTS studio (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    row_count INT NOT NULL DEFAULT 10,
    col_count INT NOT NULL DEFAULT 15,
    introduction TEXT,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 剧目表
CREATE TABLE IF NOT EXISTS play (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type VARCHAR(50),
    language VARCHAR(50),
    duration INT,
    price DECIMAL(10,2),
    introduction TEXT,
    poster VARCHAR(500),
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 演出计划表
CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    play_id BIGINT NOT NULL,
    studio_id BIGINT NOT NULL,
    show_time DATETIME NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (play_id) REFERENCES play(id),
    FOREIGN KEY (studio_id) REFERENCES studio(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 座位表
CREATE TABLE IF NOT EXISTS seat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    studio_id BIGINT NOT NULL,
    seat_row INT NOT NULL,
    seat_col INT NOT NULL,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (studio_id) REFERENCES studio(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 员工表
CREATE TABLE IF NOT EXISTS employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    password VARCHAR(100) NOT NULL,
    role_id BIGINT,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 客户表
CREATE TABLE IF NOT EXISTS customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    avatar VARCHAR(500),
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 票表
CREATE TABLE IF NOT EXISTS ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    lock_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (schedule_id) REFERENCES schedule(id),
    FOREIGN KEY (seat_id) REFERENCES seat(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 销售订单表
CREATE TABLE IF NOT EXISTS sale (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    employee_id BIGINT,
    customer_id BIGINT,
    total_money DECIMAL(10,2) NOT NULL,
    ticket_count INT NOT NULL DEFAULT 0,
    type INT NOT NULL DEFAULT 1,
    status INT NOT NULL DEFAULT 1,
    pay_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (customer_id) REFERENCES customer(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 销售明细表
CREATE TABLE IF NOT EXISTS sale_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    ticket_id BIGINT NOT NULL,
    price DECIMAL(10,2),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sale_id) REFERENCES sale(id),
    FOREIGN KEY (ticket_id) REFERENCES ticket(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认管理员账户
INSERT INTO employee (job_id, name, password, status) VALUES ('ADMIN001', 'admin', 'admin123', 1);

-- 插入示例演出厅
INSERT INTO studio (name, row_count, col_count, introduction, status) VALUES
('Studio 1', 10, 15, 'Large studio', 1),
('Studio 2', 8, 12, 'Medium studio', 1),
('Studio 3', 6, 10, 'Small studio', 1);

-- 插入示例剧目
INSERT INTO play (name, type, language, duration, price, introduction, status) VALUES
                                                                                   ('Dream of Red Chamber', '话剧', '中文', 180, 280.00, '本剧改编自中国古典文学巨著《红楼梦》，以贾宝玉与林黛玉的爱情悲剧为主线，展现贾府由盛转衰的历史画卷。全剧以精致的舞台美术、华美的服饰造型和深情的演绎，再现了大观园中的悲欢离合。', 1),
                                                                                   ('Swan Lake', '芭蕾舞剧', '无对白', 120, 380.00, '《天鹅湖》是柴可夫斯基创作的经典芭蕾舞剧，讲述王子齐格弗里德与被魔法变成白天鹅的公主奥杰塔之间的爱情故事。经典的"四小天鹅舞"更是芭蕾史上最著名的舞段之一。', 1),
                                                                                   ('Carmen', '歌剧', '中文', 150, 320.00, '《卡门》是法国作曲家比才创作的四幕歌剧，讲述了美丽而狂野的吉普赛女郎卡门与士兵唐·何塞之间的爱情悲剧。剧中《哈巴涅拉》《斗牛士之歌》等经典唱段广为流传。', 1),
                                                                                   ('Butterfly Lovers', '舞剧', '中文', 100, 220.00, '《梁山伯与祝英台》是中国四大民间传说之一，被誉为"东方的罗密欧与朱丽叶"。本舞剧以优美的中国古典舞语汇和感人的音乐，重新诠释这一流传千年的经典爱情故事。', 1);


-- 为每个演出厅生成座位
INSERT INTO seat (studio_id, seat_row, seat_col, status)
SELECT s.id, r.row_num, c.col_num, 1
FROM studio s
CROSS JOIN (SELECT 1 row_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) r
CROSS JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15) c
WHERE r.row_num <= s.row_count AND c.col_num <= s.col_count;