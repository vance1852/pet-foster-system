-- 宠物寄养管理系统数据库初始化脚本
-- Database: pet_foster

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS pet_foster DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pet_foster;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 宠物表
DROP TABLE IF EXISTS `pet`;
CREATE TABLE `pet` (
    `pet_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '宠物ID',
    `pet_name` VARCHAR(50) NOT NULL COMMENT '宠物名称',
    `pet_type` VARCHAR(20) NOT NULL COMMENT '宠物类型: DOG/CAT/BIRD/OTHER',
    `breed` VARCHAR(50) DEFAULT NULL COMMENT '品种',
    `age` INT DEFAULT NULL COMMENT '年龄(月)',
    `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '体重(kg)',
    `health_status` VARCHAR(50) DEFAULT '健康' COMMENT '健康状况',
    `special_requirements` TEXT DEFAULT NULL COMMENT '特殊要求',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '宠物头像',
    `owner_id` BIGINT NOT NULL COMMENT '主人ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`pet_id`),
    KEY `idx_owner_id` (`owner_id`),
    KEY `idx_pet_type` (`pet_type`),
    CONSTRAINT `fk_pet_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物表';

-- 房间表
DROP TABLE IF EXISTS `room`;
CREATE TABLE `room` (
    `room_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '房间ID',
    `room_number` VARCHAR(20) NOT NULL COMMENT '房间号',
    `room_type` VARCHAR(30) NOT NULL COMMENT '房间类型: STANDARD/DELUXE/VIP',
    `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/RESERVED/OCCUPIED/CLEANING',
    `price_per_day` DECIMAL(10,2) NOT NULL COMMENT '每日价格',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `capacity` INT NOT NULL DEFAULT 1 COMMENT '容纳宠物数量',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`room_id`),
    UNIQUE KEY `uk_room_number` (`room_number`),
    KEY `idx_room_type` (`room_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房间表';

-- 服务项目表
DROP TABLE IF EXISTS `service_item`;
CREATE TABLE `service_item` (
    `service_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '服务ID',
    `service_name` VARCHAR(50) NOT NULL COMMENT '服务名称',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`service_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务项目表';

-- 寄养订单表
DROP TABLE IF EXISTS `foster_order`;
CREATE TABLE `foster_order` (
    `order_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `pet_id` BIGINT DEFAULT NULL COMMENT '宠物ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `room_id` BIGINT DEFAULT NULL COMMENT '房间ID',
    `start_time` DATETIME NOT NULL COMMENT '寄养开始时间',
    `end_time` DATETIME NOT NULL COMMENT '寄养结束时间',
    `room_type` VARCHAR(30) DEFAULT NULL COMMENT '房间类型',
    `service_package` VARCHAR(50) DEFAULT NULL COMMENT '服务套餐',
    `total_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/CONFIRMED/IN_PROGRESS/COMPLETED/CANCELLED',
    `remarks` TEXT DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`order_id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_pet_id` (`pet_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`),
    CONSTRAINT `fk_order_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`pet_id`) ON DELETE SET NULL,
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
    CONSTRAINT `fk_order_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`room_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养订单表';

-- 订单-服务关联表
DROP TABLE IF EXISTS `order_service`;
CREATE TABLE `order_service` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `service_id` BIGINT NOT NULL COMMENT '服务ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_service_id` (`service_id`),
    CONSTRAINT `fk_os_order` FOREIGN KEY (`order_id`) REFERENCES `foster_order` (`order_id`) ON DELETE CASCADE,
    CONSTRAINT `fk_os_service` FOREIGN KEY (`service_id`) REFERENCES `service_item` (`service_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单-服务关联表';

-- 日常记录表
DROP TABLE IF EXISTS `daily_record`;
CREATE TABLE `daily_record` (
    `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `record_date` DATE NOT NULL COMMENT '记录日期',
    `diet` VARCHAR(100) DEFAULT NULL COMMENT '饮食情况',
    `defecation` VARCHAR(100) DEFAULT NULL COMMENT '排便情况',
    `activity` VARCHAR(100) DEFAULT NULL COMMENT '活动情况',
    `spirit` VARCHAR(50) DEFAULT NULL COMMENT '精神状态',
    `remarks` TEXT DEFAULT NULL COMMENT '备注',
    `media_urls` TEXT DEFAULT NULL COMMENT '图片/视频链接(JSON数组)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`record_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_record_date` (`record_date`),
    CONSTRAINT `fk_record_order` FOREIGN KEY (`order_id`) REFERENCES `foster_order` (`order_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='日常记录表';

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `log_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `operation` VARCHAR(50) NOT NULL COMMENT '操作类型',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `params` TEXT DEFAULT NULL COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `result` TINYINT DEFAULT NULL COMMENT '操作结果: 0-失败 1-成功',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `cost_time` BIGINT DEFAULT NULL COMMENT '耗时(ms)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`log_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 初始化数据

-- 管理员账号 (密码: admin123) - 使用SHA256加密
INSERT INTO `user` (`username`, `password`, `phone`, `email`, `role`, `status`) VALUES
('admin', 'YWRtaW4xMjM=', '13800000000', 'admin@petfoster.com', 'ADMIN', 1);

-- 测试用户 (密码: user123) - 使用SHA256加密
INSERT INTO `user` (`username`, `password`, `phone`, `email`, `address`, `role`, `status`) VALUES
('testuser', 'dXNlcjEyMw==', '13800000001', 'user@petfoster.com', '北京市朝阳区xxx街道', 'USER', 1),
('zhangsan', 'dXNlcjEyMw==', '13900001111', 'zhangsan@example.com', '上海市浦东新区陆家嘴', 'USER', 1),
('lisi', 'dXNlcjEyMw==', '13900002222', 'lisi@example.com', '广州市天河区珠江新城', 'USER', 1),
('wangwu', 'dXNlcjEyMw==', '13900003333', 'wangwu@example.com', '深圳市南山区科技园', 'USER', 1),
('zhaoliu', 'dXNlcjEyMw==', '13900004444', 'zhaoliu@example.com', '杭州市西湖区文三路', 'USER', 1);

-- 房间数据
INSERT INTO `room` (`room_number`, `room_type`, `status`, `price_per_day`, `description`, `capacity`) VALUES
('A101', 'STANDARD', 'RESERVED', 80.00, '标准单间，适合小型宠物', 1),
('A102', 'STANDARD', 'OCCUPIED', 80.00, '标准单间，适合小型宠物', 1),
('A103', 'STANDARD', 'RESERVED', 80.00, '标准单间，适合小型宠物', 1),
('B201', 'DELUXE', 'AVAILABLE', 150.00, '豪华间，空间宽敞，配有玩具', 2),
('B202', 'DELUXE', 'AVAILABLE', 150.00, '豪华间，空间宽敞，配有玩具', 2),
('C301', 'VIP', 'OCCUPIED', 280.00, 'VIP套房，独立活动区，24小时监控', 3),
('C302', 'VIP', 'RESERVED', 280.00, 'VIP套房，独立活动区，24小时监控', 3);

-- 服务项目数据
INSERT INTO `service_item` (`service_name`, `description`, `price`, `status`) VALUES
('基础护理', '每日梳毛、清洁耳朵、修剪指甲', 30.00, 1),
('洗澡美容', '专业洗浴、吹干造型', 80.00, 1),
('遛狗服务', '每日两次户外遛狗，每次30分钟', 50.00, 1),
('健康检查', '每日体温、体重监测，异常及时通知', 20.00, 1),
('视频直播', '24小时实时视频查看宠物状态', 15.00, 1),
('特殊饮食', '根据宠物需求定制饮食方案', 40.00, 1),
('陪玩互动', '专人陪伴玩耍，每日1小时', 60.00, 1);

-- 宠物数据
INSERT INTO `pet` (`pet_name`, `pet_type`, `breed`, `age`, `weight`, `health_status`, `special_requirements`, `owner_id`) VALUES
('旺财', 'DOG', '金毛寻回犬', 24, 28.50, '健康', '喜欢玩球，每天需要遛2次', 2),
('小白', 'DOG', '萨摩耶', 18, 22.00, '健康', '毛发需要经常梳理', 2),
('咪咪', 'CAT', '英国短毛猫', 12, 4.50, '健康', '胆小怕生，需要安静环境', 3),
('花花', 'CAT', '布偶猫', 8, 3.80, '健康', '喜欢被抚摸', 3),
('豆豆', 'DOG', '柯基', 36, 12.00, '健康', '腿短，注意不要让它跳高', 4),
('球球', 'DOG', '泰迪', 24, 5.50, '轻微皮肤过敏', '需要低敏狗粮', 4),
('小黄', 'BIRD', '虎皮鹦鹉', 6, 0.05, '健康', '喜欢听音乐', 5),
('大橘', 'CAT', '橘猫', 48, 8.00, '偏胖', '需要控制饮食', 5),
('黑妞', 'DOG', '拉布拉多', 30, 30.00, '健康', '非常活泼，需要大量运动', 6),
('雪球', 'CAT', '波斯猫', 24, 4.20, '健康', '长毛需要每日梳理', 6);

-- 订单数据
INSERT INTO `foster_order` (`order_no`, `pet_id`, `user_id`, `room_id`, `start_time`, `end_time`, `room_type`, `total_amount`, `status`, `remarks`) VALUES
('FO20260201001', 1, 2, 4, '2026-02-01 10:00:00', '2026-02-05 10:00:00', 'DELUXE', 750.00, 'COMPLETED', '春节寄养'),
('FO20260201002', 3, 3, 1, '2026-02-01 14:00:00', '2026-02-03 14:00:00', 'STANDARD', 210.00, 'COMPLETED', '出差两天'),
('FO20260203001', 5, 4, 5, '2026-02-03 09:00:00', '2026-02-08 09:00:00', 'DELUXE', 950.00, 'COMPLETED', ''),
('FO20260205001', 2, 2, 6, '2026-02-05 11:00:00', '2026-02-10 11:00:00', 'VIP', 1540.00, 'IN_PROGRESS', 'VIP服务'),
('FO20260206001', 4, 3, 2, '2026-02-06 08:00:00', '2026-02-09 08:00:00', 'STANDARD', 290.00, 'IN_PROGRESS', ''),
('FO20260206002', 8, 5, 3, '2026-02-06 15:00:00', '2026-02-12 15:00:00', 'STANDARD', 530.00, 'CONFIRMED', '需要控制饮食'),
('FO20260207001', 9, 6, 7, '2026-02-07 10:00:00', '2026-02-14 10:00:00', 'VIP', 2100.00, 'PENDING', '需要大量运动空间'),
('FO20260207002', 6, 4, 1, '2026-02-10 09:00:00', '2026-02-15 09:00:00', 'STANDARD', 450.00, 'PENDING', '低敏狗粮');

-- 订单服务关联
INSERT INTO `order_service` (`order_id`, `service_id`, `quantity`, `subtotal`) VALUES
(1, 1, 4, 120.00),
(1, 3, 4, 200.00),
(2, 1, 2, 60.00),
(2, 5, 2, 30.00),
(3, 1, 5, 150.00),
(3, 2, 1, 80.00),
(3, 3, 5, 250.00),
(4, 1, 5, 150.00),
(4, 2, 1, 80.00),
(4, 4, 5, 100.00),
(4, 5, 5, 75.00),
(5, 1, 3, 90.00),
(5, 5, 3, 45.00),
(6, 1, 6, 180.00),
(6, 6, 6, 240.00),
(7, 1, 7, 210.00),
(7, 3, 7, 350.00),
(7, 4, 7, 140.00),
(8, 1, 5, 150.00),
(8, 6, 5, 200.00);

-- 日常记录数据
INSERT INTO `daily_record` (`order_id`, `record_date`, `diet`, `defecation`, `activity`, `spirit`, `remarks`) VALUES
(1, '2026-02-01', '正常', '正常', '活跃', '良好', '适应良好'),
(1, '2026-02-02', '食欲旺盛', '正常', '活跃', '良好', '玩球很开心'),
(1, '2026-02-03', '正常', '正常', '正常', '良好', ''),
(1, '2026-02-04', '正常', '正常', '活跃', '良好', '和其他狗狗玩耍'),
(2, '2026-02-01', '食欲不振', '正常', '安静', '一般', '刚到有点紧张'),
(2, '2026-02-02', '正常', '正常', '正常', '良好', '已经适应'),
(3, '2026-02-03', '正常', '正常', '活跃', '良好', ''),
(3, '2026-02-04', '正常', '正常', '活跃', '良好', ''),
(3, '2026-02-05', '食欲旺盛', '正常', '活跃', '良好', '非常活泼'),
(3, '2026-02-06', '正常', '正常', '正常', '良好', ''),
(3, '2026-02-07', '正常', '正常', '活跃', '良好', ''),
(4, '2026-02-05', '正常', '正常', '活跃', '良好', '毛发梳理完成'),
(4, '2026-02-06', '正常', '正常', '活跃', '良好', ''),
(5, '2026-02-06', '正常', '正常', '安静', '良好', '很乖巧');
