SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS hotel_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_management;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'ADMIN/USER',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1-启用 0-禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 房间类型表
CREATE TABLE IF NOT EXISTS room_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '类型名称',
    description TEXT COMMENT '描述',
    photo_url VARCHAR(500) COMMENT '照片URL',
    price DECIMAL(10,2) NOT NULL COMMENT '对外报价',
    capacity INT NOT NULL DEFAULT 2 COMMENT '容纳人数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1-启用 0-停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 房间表
CREATE TABLE IF NOT EXISTS room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL UNIQUE COMMENT '房间号',
    room_type_id BIGINT NOT NULL COMMENT '房间类型ID',
    floor INT COMMENT '楼层',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE-空闲 OCCUPIED-已入住 MAINTENANCE-维护中',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_type_id) REFERENCES room_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 房价调整记录表
CREATE TABLE IF NOT EXISTS price_adjustment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_type_id BIGINT NOT NULL COMMENT '房间类型ID',
    old_price DECIMAL(10,2) NOT NULL COMMENT '调整前价格',
    new_price DECIMAL(10,2) NOT NULL COMMENT '调整后价格',
    reason VARCHAR(255) COMMENT '调价原因',
    operator VARCHAR(50) COMMENT '操作人',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_type_id) REFERENCES room_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 入住记录表
CREATE TABLE IF NOT EXISTS check_in_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    guest_name VARCHAR(50) NOT NULL COMMENT '客人姓名',
    id_card VARCHAR(18) NOT NULL COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    room_type_name VARCHAR(50) COMMENT '房间类型名称',
    check_in_price DECIMAL(10,2) NOT NULL COMMENT '入住时房间单价(锁定价格)',
    planned_days INT NOT NULL COMMENT '计划入住天数',
    deposit DECIMAL(10,2) NOT NULL COMMENT '押金金额',
    deposit_balance DECIMAL(10,2) NOT NULL COMMENT '押金余额',
    check_in_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入住时间',
    expected_checkout_time DATETIME NOT NULL COMMENT '预计退房时间',
    actual_checkout_time DATETIME COMMENT '实际退房时间',
    status VARCHAR(20) NOT NULL DEFAULT 'CHECKED_IN' COMMENT 'CHECKED_IN-已入住 CHECKED_OUT-已退房',
    total_consumption DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '总消费金额',
    refund_amount DECIMAL(10,2) COMMENT '退还金额',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES room(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 续房记录表
CREATE TABLE IF NOT EXISTS renewal_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_in_id BIGINT NOT NULL COMMENT '入住记录ID',
    extra_days INT NOT NULL COMMENT '续住天数',
    extra_deposit DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '补缴押金',
    new_expected_checkout_time DATETIME NOT NULL COMMENT '新的预计退房时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (check_in_id) REFERENCES check_in_record(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 消费记录表
CREATE TABLE IF NOT EXISTS consumption_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_in_id BIGINT NOT NULL COMMENT '入住记录ID',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    category VARCHAR(50) NOT NULL COMMENT '消费类别: DINING-餐饮 BEVERAGE-饮料 OTHER-其他',
    description VARCHAR(255) COMMENT '消费描述',
    amount DECIMAL(10,2) NOT NULL COMMENT '消费金额',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (check_in_id) REFERENCES check_in_record(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 初始管理员 (密码由DataInitializer在运行时用BCrypt编码)
INSERT INTO sys_user (username, password, nickname, role, status)
VALUES ('admin', 'TEMP_WILL_BE_REPLACED', '系统管理员', 'ADMIN', 1);

-- 房间类型种子数据
INSERT INTO room_type (name, description, photo_url, price, capacity) VALUES
('标准间', '温馨舒适的标准双人房，配备独立卫浴、空调、电视、免费WiFi。', '/images/standard.png', 288.00, 2),
('单人间', '精致单人房，配备大床、独立卫浴、办公桌、免费WiFi，适合商务出行。', '/images/single.png', 198.00, 1),
('豪华间', '豪华装修大床房，超大空间，配备浴缸、迷你吧、高速WiFi、智能家居系统。', '/images/deluxe.png', 588.00, 2),
('总统套房', '顶级总统套房，独立客厅、卧室、书房，全景落地窗，专属管家服务。', '/images/presidential.png', 1688.00, 4),
('家庭房', '宽敞家庭房，一大一小双床设计，儿童友好设施，适合家庭出游。', '/images/family.png', 458.00, 3);

-- 房间种子数据
INSERT INTO room (room_number, room_type_id, floor, status) VALUES
('101', 1, 1, 'AVAILABLE'),
('102', 1, 1, 'AVAILABLE'),
('103', 1, 1, 'AVAILABLE'),
('201', 2, 2, 'AVAILABLE'),
('202', 2, 2, 'AVAILABLE'),
('203', 2, 2, 'AVAILABLE'),
('301', 3, 3, 'AVAILABLE'),
('302', 3, 3, 'AVAILABLE'),
('401', 4, 4, 'AVAILABLE'),
('501', 5, 5, 'AVAILABLE'),
('502', 5, 5, 'AVAILABLE'),
('104', 1, 1, 'MAINTENANCE'),
('303', 3, 3, 'AVAILABLE'),
('204', 2, 2, 'AVAILABLE'),
('105', 1, 1, 'AVAILABLE');

-- 模拟一些入住数据
INSERT INTO check_in_record (guest_name, id_card, phone, room_id, room_number, room_type_name, check_in_price, planned_days, deposit, deposit_balance, check_in_time, expected_checkout_time, status, total_consumption) VALUES
('张三', '110101199001011234', '13800138001', 1, '101', '标准间', 288.00, 3, 1296.00, 946.00, '2026-02-24 14:00:00', '2026-02-27 12:00:00', 'CHECKED_IN', 350.00),
('李四', '110101199202022345', '13900139002', 4, '201', '单人间', 198.00, 2, 594.00, 594.00, '2026-02-25 15:00:00', '2026-02-27 12:00:00', 'CHECKED_IN', 0.00);

-- 更新被入住的房间状态
UPDATE room SET status = 'OCCUPIED' WHERE room_number IN ('101', '201');

-- 模拟消费记录
INSERT INTO consumption_record (check_in_id, room_number, category, description, amount) VALUES
(1, '101', 'DINING', '中餐厅午餐', 168.00),
(1, '101', 'BEVERAGE', '迷你吧饮料', 82.00),
(1, '101', 'DINING', '客房送餐服务', 100.00);

-- 一些已退房的历史记录
INSERT INTO check_in_record (guest_name, id_card, phone, room_id, room_number, room_type_name, check_in_price, planned_days, deposit, deposit_balance, check_in_time, expected_checkout_time, actual_checkout_time, status, total_consumption, refund_amount) VALUES
('王五', '110101198803033456', '13700137003', 7, '301', '豪华间', 588.00, 2, 1764.00, 0, '2026-02-20 10:00:00', '2026-02-22 12:00:00', '2026-02-22 11:30:00', 'CHECKED_OUT', 280.00, 308.00),
('赵六', '110101199504044567', '13600136004', 2, '102', '标准间', 288.00, 1, 432.00, 0, '2026-02-21 16:00:00', '2026-02-22 12:00:00', '2026-02-22 10:00:00', 'CHECKED_OUT', 50.00, 94.00);

-- 历史消费记录
INSERT INTO consumption_record (check_in_id, room_number, category, description, amount) VALUES
(3, '301', 'DINING', '自助早餐', 88.00),
(3, '301', 'DINING', '西餐厅晚餐', 192.00),
(4, '102', 'BEVERAGE', '大堂吧咖啡', 50.00);

-- 价格调整历史记录
INSERT INTO price_adjustment (room_type_id, old_price, new_price, reason, operator, created_at) VALUES
(1, 258.00, 288.00, '春节假期上调', 'admin', '2026-01-20 09:00:00'),
(3, 528.00, 588.00, '装修升级后调价', 'admin', '2026-02-01 10:00:00');
