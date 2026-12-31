CREATE DATABASE IF NOT EXISTS mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall;

-- 首页轮播
DROP TABLE IF EXISTS banner;
CREATE TABLE banner (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    title     VARCHAR(100) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    sort      INT NOT NULL DEFAULT 0
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 商品分类
DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    sort INT NOT NULL DEFAULT 0
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 商品
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    category_id INT NOT NULL,
    name        VARCHAR(100)  NOT NULL,
    subtitle    VARCHAR(200)  DEFAULT NULL,
    image_url   VARCHAR(500)  DEFAULT NULL,
    detail      TEXT,
    price       DECIMAL(10, 2) NOT NULL,
    stock       INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_category_id (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 购物车
DROP TABLE IF EXISTS cart_item;
CREATE TABLE cart_item (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 订单
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    order_no         VARCHAR(32) NOT NULL,
    user_id          INT NOT NULL,
    total_amount     DECIMAL(10, 2) NOT NULL,
    receiver_name    VARCHAR(50) NOT NULL,
    receiver_phone   VARCHAR(20) NOT NULL,
    receiver_address VARCHAR(200) NOT NULL,
    status           TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已发货 3已完成 4已取消',
    create_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 订单明细
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    order_id      INT NOT NULL,
    product_id    INT NOT NULL,
    product_name  VARCHAR(100) NOT NULL,
    product_image VARCHAR(500) DEFAULT NULL,
    price         DECIMAL(10, 2) NOT NULL,
    quantity      INT NOT NULL,
    KEY idx_order_id (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 后台管理员
DROP TABLE IF EXISTS admin_user;
CREATE TABLE admin_user (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(64) NOT NULL COMMENT 'MD5(明文密码 + mzt-mall)',
    nickname VARCHAR(50) DEFAULT NULL,
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 初始化数据
INSERT INTO banner (title, image_url, sort) VALUES
('新品首发 好物精选', 'https://picsum.photos/seed/mall-banner1/1200/400', 1),
('数码狂欢 满减优惠', 'https://picsum.photos/seed/mall-banner2/1200/400', 2),
('居家好物 品质生活', 'https://picsum.photos/seed/mall-banner3/1200/400', 3);

INSERT INTO category (name, sort) VALUES
('手机数码', 1), ('电脑办公', 2), ('家用电器', 3), ('服饰鞋包', 4);

INSERT INTO product (category_id, name, subtitle, image_url, detail, price, stock) VALUES
(1, '智能手机 Pro 12', '骁龙旗舰芯片，2K 曲面屏', 'https://picsum.photos/seed/mall-p1/600/600', '6.7 英寸 2K 屏幕，5000mAh 大电池，支持 120W 快充。', 3999.00, 100),
(1, '无线降噪耳机', '主动降噪，续航 30 小时', 'https://picsum.photos/seed/mall-p2/600/600', '混合主动降噪，蓝牙 5.3，支持无线充电。', 499.00, 200),
(2, '轻薄笔记本电脑 14', '16G + 512G，办公学习利器', 'https://picsum.photos/seed/mall-p3/600/600', '14 英寸 2.8K 屏幕，全金属机身，重约 1.3kg。', 5299.00, 50),
(2, '机械键盘 87 键', '热插拔轴体，RGB 背光', 'https://picsum.photos/seed/mall-p4/600/600', '87 键紧凑配列，支持有线/蓝牙/2.4G 三模连接。', 299.00, 150),
(3, '变频空调 1.5 匹', '一级能效，静音省电', 'https://picsum.photos/seed/mall-p5/600/600', '新一级能效，快速冷暖，自清洁功能。', 2699.00, 30),
(3, '智能电饭煲 4L', '24 小时预约，柴火饭模式', 'https://picsum.photos/seed/mall-p6/600/600', '4L 大容量，适合 2-6 人家庭，不粘内胆。', 399.00, 80),
(4, '休闲运动卫衣', '纯棉面料，宽松百搭', 'https://picsum.photos/seed/mall-p7/600/600', '240g 纯棉面料，男女同款，多色可选。', 159.00, 300),
(4, '轻便跑步鞋', '缓震回弹，透气舒适', 'https://picsum.photos/seed/mall-p8/600/600', '网面透气鞋身，EVA 缓震中底，日常通勤跑步皆可。', 239.00, 220);

-- 默认管理员 admin / admin123（密码存储：MD5(明文 + 盐 mzt-mall)）
INSERT INTO admin_user (username, password, nickname) VALUES
('admin', MD5(CONCAT('admin123', 'mzt-mall')), '超级管理员');
