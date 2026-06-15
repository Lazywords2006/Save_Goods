-- =====================================================
--  周边寄售管理系统 - 数据库建表脚本
--  数据库：MySQL 8.x   字符集：utf8mb4
--  使用：在 MySQL 中执行本脚本即可创建库、表和初始数据
-- =====================================================

CREATE DATABASE IF NOT EXISTS zhoubian_db DEFAULT CHARACTER SET utf8mb4;
USE zhoubian_db;

-- 为方便重复执行，先删除旧表（注意：会清空数据）
DROP TABLE IF EXISTS settlement;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS goods;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS `user`;

-- 用户表：管理员 + 普通会员（寄售者兼买家）
CREATE TABLE `user` (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码（实训用明文，生产应加密）',
    real_name   VARCHAR(50)  COMMENT '昵称/姓名',
    phone       VARCHAR(20)  COMMENT '联系电话',
    role        VARCHAR(10)  NOT NULL DEFAULT 'member' COMMENT 'admin=管理员 member=会员',
    balance     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '寄售结算后到账余额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 周边分类表
CREATE TABLE category (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort_order INT DEFAULT 0 COMMENT '排序号'
) COMMENT '周边分类表';

-- 寄售商品表
CREATE TABLE goods (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(100) NOT NULL COMMENT '商品标题',
    ip_name         VARCHAR(50)  COMMENT '作品/IP，如 原神、初音未来',
    category_id     INT          COMMENT '分类ID',
    seller_id       INT          NOT NULL COMMENT '寄售者ID',
    price           DECIMAL(10,2) NOT NULL COMMENT '寄售价',
    quality         VARCHAR(20)  COMMENT '品相，如 全新/几乎全新/有瑕疵',
    description     VARCHAR(500) COMMENT '描述',
    image           VARCHAR(200) COMMENT '图片文件名',
    commission_rate DECIMAL(4,2) NOT NULL DEFAULT 0.10 COMMENT '平台佣金比例',
    status          INT NOT NULL DEFAULT 0 COMMENT '0待审核 1在售 2已售 3下架 4驳回',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    audit_time      DATETIME COMMENT '审核时间'
) COMMENT '寄售商品表';

-- 订单表
CREATE TABLE orders (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    order_no    VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    goods_id    INT NOT NULL COMMENT '商品ID',
    buyer_id    INT NOT NULL COMMENT '买家ID',
    amount      DECIMAL(10,2) NOT NULL COMMENT '成交金额',
    status      INT NOT NULL DEFAULT 0 COMMENT '0待付款 1已完成 2已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    pay_time    DATETIME COMMENT '付款时间'
) COMMENT '订单表';

-- 结算表：成交后平台结算给寄售者
CREATE TABLE settlement (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    goods_id    INT NOT NULL,
    order_id    INT NOT NULL,
    seller_id   INT NOT NULL COMMENT '寄售者ID',
    amount      DECIMAL(10,2) NOT NULL COMMENT '成交金额',
    commission  DECIMAL(10,2) NOT NULL COMMENT '平台佣金',
    actual      DECIMAL(10,2) NOT NULL COMMENT '寄售者实得',
    status      INT NOT NULL DEFAULT 0 COMMENT '0待结算 1已结算',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    settle_time DATETIME COMMENT '结算时间'
) COMMENT '结算表';

-- =============== 初始数据 ===============
-- 管理员账号：admin / admin123
INSERT INTO `user`(username,password,real_name,phone,role)
VALUES ('admin','admin123','管理员','13800000000','admin');
-- 测试会员：user1 / 123456
INSERT INTO `user`(username,password,real_name,phone,role)
VALUES ('user1','123456','小谷子','13900000000','member');

INSERT INTO category(name,sort_order) VALUES
('手办',1),('吧唧/徽章',2),('亚克力立牌',3),
('海报/色纸',4),('挂件/钥匙扣',5),('其他',99);
