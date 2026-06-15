-- =====================================================
--  周边寄售管理系统 - 数据库建表脚本
--  数据库：MySQL 8.x   字符集：utf8mb4
--  使用：在 MySQL 中执行本脚本即可创建库、表和初始数据
-- =====================================================

CREATE DATABASE IF NOT EXISTS zhoubian_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE zhoubian_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS settlement;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS goods;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS `user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户表：管理员 + 普通会员（寄售者兼买家）
CREATE TABLE `user` (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码（实训用明文，生产应加密）',
    real_name   VARCHAR(50)  COMMENT '昵称/姓名',
    phone       VARCHAR(20)  COMMENT '联系电话',
    role        VARCHAR(10)  NOT NULL DEFAULT 'member' COMMENT 'admin=管理员 member=会员 guest=线下散客',
    balance     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '寄售结算后到账余额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 周边分类表
CREATE TABLE category (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort_order INT DEFAULT 0 COMMENT '排序号'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周边分类表';

-- 寄售商品表：支持自助入库、手写价签、入库认领和货架区管理
CREATE TABLE goods (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(100) COMMENT '品名（认领时录入，OCR 辅助）',
    tag_name        VARCHAR(50)  COMMENT '手写价签上的寄售人名（OCR 读取，用于认领匹配）',
    ip_name         VARCHAR(50)  COMMENT '作品/IP，如 原神、初音未来',
    category_id     INT          COMMENT '分类ID（粗分时确定大类）',
    seller_id       INT          COMMENT '寄售者ID；待认领时为空，认领后绑定',
    price           DECIMAL(10,2) COMMENT '价格（手写价签内容，OCR 辅助）',
    commission_rate DECIMAL(4,2) NOT NULL DEFAULT 0.10 COMMENT '平台佣金比例，如 0.10',
    quality         VARCHAR(20)  COMMENT '品相，如 全新/几乎全新/有瑕疵',
    description     VARCHAR(500) COMMENT '描述',
    image           VARCHAR(200) COMMENT '实物 / 价签照片文件名',
    location        VARCHAR(50)  COMMENT '货架区 / 库位，如 手办区-A架-2层',
    status          INT NOT NULL DEFAULT 0 COMMENT '0待认领 1在售 2已售 3已下架 4已退回',
    intake_time     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库 / 粗分时间',
    claim_time      DATETIME COMMENT '入库认领时间',
    CONSTRAINT fk_goods_category FOREIGN KEY (category_id) REFERENCES category(id),
    CONSTRAINT fk_goods_seller FOREIGN KEY (seller_id) REFERENCES `user`(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寄售商品表';

-- 订单表：支持线上下单、线下成交、到店取货和出库 OCR 认领核销
CREATE TABLE orders (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    goods_id        INT NOT NULL COMMENT '商品ID',
    buyer_id        INT NOT NULL COMMENT '买家ID；线下散客可用统一账号',
    amount          DECIMAL(10,2) NOT NULL COMMENT '成交金额',
    channel         VARCHAR(10) NOT NULL DEFAULT 'online' COMMENT 'online=线上 offline=线下',
    pickup_status   INT NOT NULL DEFAULT 0 COMMENT '0待取货 1已出库取货',
    out_image       VARCHAR(200) COMMENT '出库照片（售货员拍摄的手写价签）',
    out_ocr_text    VARCHAR(100) COMMENT 'OCR 识别出的价签文本',
    out_time        DATETIME COMMENT '出库 / 取货时间',
    out_operator_id INT COMMENT '出库经办售货员ID',
    status          INT NOT NULL DEFAULT 0 COMMENT '0待付款 1已完成 2已取消',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    pay_time        DATETIME COMMENT '付款时间',
    CONSTRAINT fk_orders_goods FOREIGN KEY (goods_id) REFERENCES goods(id),
    CONSTRAINT fk_orders_buyer FOREIGN KEY (buyer_id) REFERENCES `user`(id),
    CONSTRAINT fk_orders_operator FOREIGN KEY (out_operator_id) REFERENCES `user`(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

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
    settle_time DATETIME COMMENT '结算时间',
    CONSTRAINT fk_settlement_goods FOREIGN KEY (goods_id) REFERENCES goods(id),
    CONSTRAINT fk_settlement_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_settlement_seller FOREIGN KEY (seller_id) REFERENCES `user`(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算表';

-- =============== 初始数据 ===============
-- 管理员账号：admin / admin123
INSERT INTO `user`(username, password, real_name, phone, role)
VALUES ('admin', 'admin123', '管理员', '13800000000', 'admin');

-- 测试会员：user1 / 123456
INSERT INTO `user`(username, password, real_name, phone, role, balance)
VALUES ('user1', '123456', '小谷子', '13900000000', 'member', 0.00);

-- 线下散客账号：offline_guest / guest123，仅用于记录线下成交
INSERT INTO `user`(username, password, real_name, phone, role)
VALUES ('offline_guest', 'guest123', '线下散客', '', 'guest');

INSERT INTO category(name, sort_order) VALUES
('手办', 1),
('吧唧/徽章', 2),
('亚克力立牌', 3),
('海报/色纸', 4),
('挂件/钥匙扣', 5),
('其他', 99);

-- 一条待认领样例：店员粗分后建立，占位等待寄售者认领
INSERT INTO goods(title, tag_name, ip_name, category_id, seller_id, price, quality, image, location, status)
VALUES ('初音未来吧唧', '小谷子', '初音未来', 2, NULL, 25.00, '几乎全新', 'sample-badge.jpg', '吧唧区-A架-1层', 0);

-- 一条在售样例：已被会员认领并上架
INSERT INTO goods(title, tag_name, ip_name, category_id, seller_id, price, quality, image, location, status, claim_time)
VALUES ('原神亚克力立牌', '小谷子', '原神', 3, 2, 58.00, '全新', 'sample-stand.jpg', '立牌区-B架-2层', 1, NOW());
