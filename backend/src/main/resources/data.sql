INSERT INTO sys_user (username, password, nickname, role, status)
VALUES ('admin', 'TEMP_WILL_BE_REPLACED', '系统管理员', 'ADMIN', 1);

INSERT INTO room_type (id, name, description, photo_url, price, capacity) VALUES
(1, '标准间', '温馨舒适的标准双人房，配备独立卫浴、空调、电视、免费WiFi。', '/images/standard.png', 288.00, 2),
(2, '单人间', '精致单人房，配备大床、独立卫浴、办公桌、免费WiFi，适合商务出行。', '/images/single.png', 198.00, 1),
(3, '豪华间', '豪华装修大床房，超大空间，配备浴缸、迷你吧、高速WiFi、智能家居系统。', '/images/deluxe.png', 588.00, 2),
(4, '总统套房', '顶级总统套房，独立客厅、卧室、书房，全景落地窗，专属管家服务。', '/images/presidential.png', 1688.00, 4),
(5, '家庭房', '宽敞家庭房，一大一小双床设计，儿童友好设施，适合家庭出游。', '/images/family.png', 458.00, 3);

INSERT INTO room (id, room_number, room_type_id, floor, status) VALUES
(1, '101', 1, 1, 'AVAILABLE'),
(2, '102', 1, 1, 'AVAILABLE'),
(3, '103', 1, 1, 'AVAILABLE'),
(4, '201', 2, 2, 'AVAILABLE'),
(5, '202', 2, 2, 'AVAILABLE'),
(6, '203', 2, 2, 'AVAILABLE'),
(7, '301', 3, 3, 'AVAILABLE'),
(8, '302', 3, 3, 'AVAILABLE'),
(9, '401', 4, 4, 'AVAILABLE'),
(10, '501', 5, 5, 'AVAILABLE'),
(11, '502', 5, 5, 'AVAILABLE'),
(12, '104', 1, 1, 'MAINTENANCE'),
(13, '303', 3, 3, 'AVAILABLE'),
(14, '204', 2, 2, 'AVAILABLE'),
(15, '105', 1, 1, 'AVAILABLE');

INSERT INTO check_in_record (id, guest_name, id_card, phone, room_id, room_number, room_type_name, check_in_price, planned_days, deposit, deposit_balance, check_in_time, expected_checkout_time, status, total_consumption) VALUES
(1, '张三', '110101199001011234', '13800138001', 1, '101', '标准间', 288.00, 3, 1296.00, 946.00, '2026-02-24 14:00:00', '2026-02-27 12:00:00', 'CHECKED_IN', 350.00),
(2, '李四', '110101199202022345', '13900139002', 4, '201', '单人间', 198.00, 2, 594.00, 594.00, '2026-02-25 15:00:00', '2026-02-27 12:00:00', 'CHECKED_IN', 0.00);

UPDATE room SET status = 'OCCUPIED' WHERE room_number IN ('101', '201');

INSERT INTO consumption_record (id, check_in_id, room_number, category, description, amount) VALUES
(1, 1, '101', 'DINING', '中餐厅午餐', 168.00),
(2, 1, '101', 'BEVERAGE', '迷你吧饮料', 82.00),
(3, 1, '101', 'DINING', '客房送餐服务', 100.00);

INSERT INTO check_in_record (id, guest_name, id_card, phone, room_id, room_number, room_type_name, check_in_price, planned_days, deposit, deposit_balance, check_in_time, expected_checkout_time, actual_checkout_time, status, total_consumption, refund_amount) VALUES
(3, '王五', '110101198803033456', '13700137003', 7, '301', '豪华间', 588.00, 2, 1764.00, 0, '2026-02-20 10:00:00', '2026-02-22 12:00:00', '2026-02-22 11:30:00', 'CHECKED_OUT', 280.00, 308.00),
(4, '赵六', '110101199504044567', '13600136004', 2, '102', '标准间', 288.00, 1, 432.00, 0, '2026-02-21 16:00:00', '2026-02-22 12:00:00', '2026-02-22 10:00:00', 'CHECKED_OUT', 50.00, 94.00);

INSERT INTO consumption_record (id, check_in_id, room_number, category, description, amount) VALUES
(4, 3, '301', 'DINING', '自助早餐', 88.00),
(5, 3, '301', 'DINING', '西餐厅晚餐', 192.00),
(6, 4, '102', 'BEVERAGE', '大堂吧咖啡', 50.00);

INSERT INTO price_adjustment (id, room_type_id, old_price, new_price, reason, operator, created_at) VALUES
(1, 1, 258.00, 288.00, '春节假期上调', 'admin', '2026-01-20 09:00:00'),
(2, 3, 528.00, 588.00, '装修升级后调价', 'admin', '2026-02-01 10:00:00');
