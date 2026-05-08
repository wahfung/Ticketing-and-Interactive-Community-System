-- 漫展票务与互动社区系统数据库初始化脚本
-- MySQL 8.0
-- 数据库: manzhan, 用户: root, 密码: jsj123

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS manzhan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE manzhan;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(500),
    bio TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 漫展表
CREATE TABLE IF NOT EXISTS exhibitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    cover_image VARCHAR(500),
    location VARCHAR(200),
    start_time DATETIME,
    end_time DATETIME,
    price DECIMAL(10,2),
    total_tickets INT DEFAULT 0,
    sold_tickets INT DEFAULT 0,
    status VARCHAR(50) DEFAULT 'upcoming',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT,
    exhibition_id BIGINT,
    quantity INT DEFAULT 1,
    total_amount DECIMAL(10,2),
    status VARCHAR(50) DEFAULT 'pending',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    paid_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (exhibition_id) REFERENCES exhibitions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 帖子表
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    images VARCHAR(1000),
    category VARCHAR(50) DEFAULT '讨论',
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT,
    user_id BIGINT,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入模拟用户数据（密码均为BCrypt加密的"123456"）
INSERT INTO users (username, password, nickname, email, phone, avatar, bio) VALUES
('coser_sakura', '$2a$10$xv6VqPrzG4gRUKp/cu4ve.tdSUSkxAl6HrvJj5F2MKXDiouxoiZMa', '樱花酱', 'sakura@example.com', '13800138001', 'https://api.dicebear.com/7.x/adventurer/svg?seed=Sakura', '资深Coser，擅长日系角色'),
('anime_master', '$2a$10$xv6VqPrzG4gRUKp/cu4ve.tdSUSkxAl6HrvJj5F2MKXDiouxoiZMa', '动漫大师', 'master@example.com', '13800138002', 'https://api.dicebear.com/7.x/adventurer/svg?seed=Master', '二次元文化爱好者'),
('cosplay_queen', '$2a$10$xv6VqPrzG4gRUKp/cu4ve.tdSUSkxAl6HrvJj5F2MKXDiouxoiZMa', 'Cos女王', 'queen@example.com', '13800138003', 'https://api.dicebear.com/7.x/adventurer/svg?seed=Queen', '专业Cosplay摄影师'),
('otaku_hero', '$2a$10$xv6VqPrzG4gRUKp/cu4ve.tdSUSkxAl6HrvJj5F2MKXDiouxoiZMa', '宅男英雄', 'hero@example.com', '13800138004', 'https://api.dicebear.com/7.x/adventurer/svg?seed=Hero', '手办收藏家'),
('miku_fan', '$2a$10$xv6VqPrzG4gRUKp/cu4ve.tdSUSkxAl6HrvJj5F2MKXDiouxoiZMa', '初音粉丝', 'miku@example.com', '13800138005', 'https://api.dicebear.com/7.x/adventurer/svg?seed=Miku', 'Vocaloid忠实粉丝');

-- 插入模拟漫展数据
INSERT INTO exhibitions (title, description, cover_image, location, start_time, end_time, price, total_tickets, sold_tickets, status) VALUES
('2024广州国际动漫展', '华南地区最大规模的动漫盛会，汇聚国内外知名动漫IP、Coser、声优见面会等精彩活动。', 'https://images.unsplash.com/photo-1612036782180-6f0b6cd846fe?w=800', '广州保利世贸博览馆', '2024-07-15 09:00:00', '2024-07-17 18:00:00', 128.00, 5000, 3256, 'ongoing'),
('上海Comic Market夏季展', '日本同人文化盛典，数千社团参展，原创同人志、Cosplay、痛车展示。', 'https://images.unsplash.com/photo-1578632767115-351597cf2477?w=800', '上海新国际博览中心', '2024-08-10 10:00:00', '2024-08-12 17:00:00', 168.00, 8000, 5420, 'upcoming'),
('北京动漫游戏嘉年华', '游戏与动漫的完美融合，电竞比赛、新游试玩、动漫周边一应俱全。', 'https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800', '北京国家会议中心', '2024-09-20 09:30:00', '2024-09-22 18:00:00', 198.00, 10000, 2180, 'upcoming'),
('成都萌趣动漫节', '西南地区二次元爱好者的天堂，声优签售、Coser大赛、动漫音乐会。', 'https://images.unsplash.com/photo-1560419015-7c427e8ae5ba?w=800', '成都世纪城新国际会展中心', '2024-10-01 09:00:00', '2024-10-03 17:00:00', 88.00, 6000, 890, 'upcoming'),
('深圳ACG文化节', '聚焦ACG文化，二次元偶像演出、手办模型展、漫画家签售会。', 'https://images.unsplash.com/photo-1594736797933-d0501ba2fe65?w=800', '深圳会展中心', '2024-11-15 10:00:00', '2024-11-17 18:00:00', 148.00, 7000, 320, 'upcoming');

-- 插入模拟帖子数据
INSERT INTO posts (user_id, title, content, images, category, view_count, like_count, comment_count) VALUES
(1, '【Cos分享】我的fate系列角色合集', '从saber到远坂凛，记录我这几年cos fate系列的心路历程。服装都是自己手工制作，道具也是纯手工打造。希望大家喜欢！', 'https://images.unsplash.com/photo-1612036782180-6f0b6cd846fe?w=400', 'Cosplay', 2345, 186, 42),
(2, '广州漫展攻略｜保姆级指南', '作为连续参加5年广州漫展的老司机，给大家分享一些实用攻略：交通路线、必打卡展位、美食推荐、防晒装备等。', 'https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400', '攻略', 5621, 423, 89),
(3, '漫展摄影技巧分享', '如何在漫展拍出高质量的Cosplay照片？从器材选择到后期修图，全方位教程来了！', 'https://images.unsplash.com/photo-1511512578047-dfb367046420?w=400', '摄影', 3214, 267, 56),
(4, '入坑手办收藏必看', '新人如何入坑手办收藏？品牌介绍、真假辨别、保养技巧、购买渠道全解析。', 'https://images.unsplash.com/photo-1560419015-7c427e8ae5ba?w=400', '手办', 4523, 312, 78),
(5, '初音未来15周年纪念', '从2007年到2024年，初音未来陪伴我们走过了15年。分享我收藏的miku周边和参加演唱会的经历。', 'https://images.unsplash.com/photo-1594736797933-d0501ba2fe65?w=400', 'Vocaloid', 6789, 521, 134);

-- 插入模拟评论数据
INSERT INTO comments (post_id, user_id, content, like_count) VALUES
(1, 2, 'saber的cos太棒了！服装质感很好，请问是自己做的吗？', 23),
(1, 3, '远坂凛的眼神还原度超高！', 15),
(2, 4, '感谢分享！正好准备去广州漫展，这个攻略太及时了', 45),
(2, 5, '请问今年有哪些值得期待的嘉宾？', 12),
(3, 1, '学到了很多，原来漫展拍照有这么多讲究', 28),
(4, 2, 'GSC和ALTER哪个更值得入手？', 19),
(5, 3, 'miku永远的神！去年的演唱会太感动了', 67);

-- 插入模拟订单数据
INSERT INTO orders (order_no, user_id, exhibition_id, quantity, total_amount, status, paid_at) VALUES
('MZ1720000001', 1, 1, 2, 256.00, 'paid', '2024-07-01 10:30:00'),
('MZ1720000002', 2, 1, 1, 128.00, 'paid', '2024-07-02 14:20:00'),
('MZ1720000003', 3, 2, 3, 504.00, 'pending', NULL),
('MZ1720000004', 4, 3, 2, 396.00, 'paid', '2024-09-01 09:15:00'),
('MZ1720000005', 5, 4, 1, 88.00, 'pending', NULL);
