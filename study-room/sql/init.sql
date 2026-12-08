-- 静舍自习室预约平台初始化脚本
CREATE DATABASE IF NOT EXISTS study_room DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE study_room;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS verify_record;
DROP TABLE IF EXISTS card_record;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS member_card;
DROP TABLE IF EXISTS reservation_slot;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS seat;
DROP TABLE IF EXISTS area;
DROP TABLE IF EXISTS store;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS employee;
SET FOREIGN_KEY_CHECKS = 1;

-- 员工
CREATE TABLE employee (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(32)  NOT NULL,
    password    VARCHAR(64)  NOT NULL,
    name        VARCHAR(32),
    phone       VARCHAR(20),
    store_id    BIGINT,
    status      TINYINT      DEFAULT 1 COMMENT '1启用 0禁用',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    UNIQUE KEY uk_username (username)
) COMMENT '员工';

-- 用户
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid      VARCHAR(64)  NOT NULL,
    nickname    VARCHAR(64),
    avatar      VARCHAR(255),
    phone       VARCHAR(20),
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    UNIQUE KEY uk_openid (openid)
) COMMENT '用户';

-- 门店
CREATE TABLE store (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(64)  NOT NULL,
    address     VARCHAR(255),
    phone       VARCHAR(20),
    open_time   TIME,
    close_time  TIME,
    status      TINYINT      DEFAULT 1 COMMENT '1营业 0打烊',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT
) COMMENT '门店';

-- 区域
CREATE TABLE area (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    store_id    BIGINT       NOT NULL,
    name        VARCHAR(64)  NOT NULL,
    description VARCHAR(255),
    price       DECIMAL(10, 2) NOT NULL COMMENT '每小时单价',
    sort        INT          DEFAULT 0,
    status      TINYINT      DEFAULT 1 COMMENT '1启用 0停用',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    KEY idx_store (store_id)
) COMMENT '区域';

-- 座位
CREATE TABLE seat (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    store_id    BIGINT      NOT NULL,
    area_id     BIGINT      NOT NULL,
    seat_no     VARCHAR(16) NOT NULL,
    row_no      INT,
    col_no      INT,
    status      TINYINT     DEFAULT 1 COMMENT '1可用 0停用',
    create_time DATETIME,
    update_time DATETIME,
    create_user BIGINT,
    update_user BIGINT,
    UNIQUE KEY uk_store_seat (store_id, seat_no),
    KEY idx_area (area_id)
) COMMENT '座位';

-- 预约单
CREATE TABLE reservation (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_no VARCHAR(32)  NOT NULL,
    user_id        BIGINT       NOT NULL,
    store_id       BIGINT       NOT NULL,
    seat_id        BIGINT       NOT NULL,
    area_id        BIGINT       NOT NULL,
    biz_date       DATE         NOT NULL,
    start_time     DATETIME     NOT NULL,
    end_time       DATETIME     NOT NULL,
    slot_start     SMALLINT     NOT NULL,
    slot_end       SMALLINT     NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL,
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '0待支付 1已预约 2使用中 3已完成 4已取消 5已过期',
    pay_status     TINYINT      DEFAULT 0 COMMENT '0未支付 1已支付 2已退款',
    pay_method     TINYINT COMMENT '1微信 2次卡',
    verify_code    VARCHAR(32),
    verify_time    DATETIME,
    cancel_reason  VARCHAR(255),
    cancel_time    DATETIME,
    create_time    DATETIME,
    update_time    DATETIME,
    create_user    BIGINT,
    update_user    BIGINT,
    UNIQUE KEY uk_reservation_no (reservation_no),
    KEY idx_user (user_id),
    KEY idx_store_date (store_id, biz_date),
    KEY idx_verify_code (verify_code)
) COMMENT '预约单';

-- 预约时段明细：唯一索引是防超卖的核心
CREATE TABLE reservation_slot (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT   NOT NULL,
    seat_id        BIGINT   NOT NULL,
    biz_date       DATE     NOT NULL,
    slot_index     SMALLINT NOT NULL,
    UNIQUE KEY uk_seat_date_slot (seat_id, biz_date, slot_index),
    KEY idx_reservation (reservation_id)
) COMMENT '预约时段明细';

-- 支付单
CREATE TABLE payment (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no     VARCHAR(32),
    reservation_id BIGINT         NOT NULL,
    user_id        BIGINT         NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL,
    status         TINYINT        DEFAULT 1 COMMENT '0待支付 1成功 2退款',
    pay_time       DATETIME,
    create_time    DATETIME,
    update_time    DATETIME,
    create_user    BIGINT,
    update_user    BIGINT,
    UNIQUE KEY uk_payment_no (payment_no),
    KEY idx_reservation (reservation_id)
) COMMENT '支付单';

-- 会员卡
CREATE TABLE member_card (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id      BIGINT         NOT NULL,
    card_no      VARCHAR(32)    NOT NULL,
    type         TINYINT        NOT NULL COMMENT '1次卡 2储值卡',
    remain_count INT            DEFAULT 0,
    balance      DECIMAL(10, 2) DEFAULT 0,
    status       TINYINT        DEFAULT 1 COMMENT '1正常 0失效',
    expire_time  DATETIME,
    create_time  DATETIME,
    update_time  DATETIME,
    create_user  BIGINT,
    update_user  BIGINT,
    UNIQUE KEY uk_card_no (card_no),
    KEY idx_user (user_id)
) COMMENT '会员卡';

-- 会员卡流水
CREATE TABLE card_record (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    card_id        BIGINT         NOT NULL,
    user_id        BIGINT         NOT NULL,
    type           TINYINT        NOT NULL COMMENT '1扣减 2充值 3退款',
    change_count   INT            DEFAULT 0,
    change_amount  DECIMAL(10, 2) DEFAULT 0,
    reservation_id BIGINT,
    remark         VARCHAR(255),
    create_time    DATETIME,
    update_time    DATETIME,
    create_user    BIGINT,
    update_user    BIGINT,
    KEY idx_card (card_id)
) COMMENT '会员卡流水';

-- 核销记录
CREATE TABLE verify_record (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    employee_id    BIGINT,
    verify_time    DATETIME,
    create_time    DATETIME,
    update_time    DATETIME,
    create_user    BIGINT,
    update_user    BIGINT,
    UNIQUE KEY uk_reservation (reservation_id)
) COMMENT '核销记录';

-- 种子数据
INSERT INTO store (id, name, address, phone, open_time, close_time, status)
VALUES (1, '静舍自习室（旗舰店）', '杭州市西湖区文一西路 888 号', '0571-88888888', '08:00:00', '22:00:00', 1);

INSERT INTO area (id, store_id, name, description, price, sort, status)
VALUES (1, 1, '静音区', '禁止交谈，适合深度专注', 5.00, 1, 1),
       (2, 1, '讨论区', '可小声讨论，适合组队学习', 8.00, 2, 1);

INSERT INTO seat (store_id, area_id, seat_no, row_no, col_no, status) VALUES
(1, 1, 'A01', 1, 1, 1), (1, 1, 'A02', 1, 2, 1), (1, 1, 'A03', 1, 3, 1), (1, 1, 'A04', 1, 4, 1),
(1, 1, 'A05', 2, 1, 1), (1, 1, 'A06', 2, 2, 1), (1, 1, 'A07', 2, 3, 1), (1, 1, 'A08', 2, 4, 1),
(1, 1, 'A09', 3, 1, 1), (1, 1, 'A10', 3, 2, 1), (1, 1, 'A11', 3, 3, 1), (1, 1, 'A12', 3, 4, 1),
(1, 1, 'A13', 4, 1, 1), (1, 1, 'A14', 4, 2, 1), (1, 1, 'A15', 4, 3, 1), (1, 1, 'A16', 4, 4, 1),
(1, 2, 'B01', 1, 1, 1), (1, 2, 'B02', 1, 2, 1), (1, 2, 'B03', 1, 3, 1),
(1, 2, 'B04', 2, 1, 1), (1, 2, 'B05', 2, 2, 1), (1, 2, 'B06', 2, 3, 1);

-- 密码为 123456 的 MD5
INSERT INTO employee (id, username, password, name, phone, store_id, status)
VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '店长', '13800000000', 1, 1);

INSERT INTO sys_user (id, openid, nickname, phone)
VALUES (1, 'mock_test', '测试用户', '13900000000');

INSERT INTO member_card (user_id, card_no, type, remain_count, balance, status, expire_time)
VALUES (1, 'C10001', 1, 10, 0.00, 1, '2027-12-31 23:59:59');
