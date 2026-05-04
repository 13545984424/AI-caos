#!/bin/bash
# 超市管理系统数据库部署脚本
# 执行方式：mysql -u root -p < deploy_database.sql

# 1. 创建数据库
CREATE DATABASE IF NOT EXISTS supermarket DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE supermarket;

# 2. 创建表结构

-- 1. 角色表
CREATE TABLE IF NOT EXISTS `role` (
  `role_id` INT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 2. 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` INT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `role_id` INT DEFAULT NULL COMMENT '角色ID',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（1-启用，0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 权限表
CREATE TABLE IF NOT EXISTS `permission` (
  `permission_id` INT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `permission_key` VARCHAR(100) NOT NULL COMMENT '权限标识',
  `parent_id` INT DEFAULT 0 COMMENT '父权限ID',
  `level` INT DEFAULT 1 COMMENT '层级',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`permission_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 4. 角色权限关联表
CREATE TABLE IF NOT EXISTS `role_permission` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` INT NOT NULL COMMENT '角色ID',
  `permission_id` INT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`),
  CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`),
  CONSTRAINT `fk_rp_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 5. 商品分类表
CREATE TABLE IF NOT EXISTS `category` (
  `category_id` INT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` INT DEFAULT 0 COMMENT '父分类ID',
  `level` INT DEFAULT 1 COMMENT '分类级别',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`category_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 6. 供应商表
CREATE TABLE IF NOT EXISTS `supplier` (
  `supplier_id` INT NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
  `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '地址',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（1-启用，0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 7. 商品表
CREATE TABLE IF NOT EXISTS `goods` (
  `goods_id` INT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `goods_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `category_id` INT DEFAULT NULL COMMENT '分类ID',
  `barcode` VARCHAR(50) DEFAULT NULL COMMENT '商品条码',
  `price` DECIMAL(10,2) NOT NULL COMMENT '商品价格',
  `cost_price` DECIMAL(10,2) DEFAULT NULL COMMENT '成本价格',
  `stock` INT DEFAULT 0 COMMENT '库存数量',
  `min_stock` INT DEFAULT 0 COMMENT '最小库存阈值',
  `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
  `status` TINYINT(1) DEFAULT 1 COMMENT '商品状态（1-正常，0-下架）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`goods_id`),
  UNIQUE KEY `uk_barcode` (`barcode`),
  KEY `idx_category_id` (`category_id`),
  CONSTRAINT `fk_goods_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 8. 会员表
CREATE TABLE IF NOT EXISTS `member` (
  `member_id` INT NOT NULL AUTO_INCREMENT COMMENT '会员ID',
  `member_name` VARCHAR(50) NOT NULL COMMENT '会员姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号码',
  `member_card` VARCHAR(50) DEFAULT NULL COMMENT '会员卡号',
  `points` INT DEFAULT 0 COMMENT '积分',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（1-正常，0-挂失）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`member_id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_member_card` (`member_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 9. 销售订单表
CREATE TABLE IF NOT EXISTS `sale_order` (
  `order_id` INT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `cashier_id` INT DEFAULT NULL COMMENT '收银员ID',
  `member_id` INT DEFAULT NULL COMMENT '会员ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `actual_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际支付金额',
  `payment_method` TINYINT DEFAULT 1 COMMENT '支付方式（1-现金，2-银行卡，3-移动支付）',
  `points_used` INT DEFAULT 0 COMMENT '使用的积分',
  `points_earned` INT DEFAULT 0 COMMENT '获得的积分',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `sale_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '销售时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_cashier_id` (`cashier_id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_sale_time` (`sale_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- 10. 销售订单明细表
CREATE TABLE IF NOT EXISTS `sale_order_item` (
  `item_id` INT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` INT NOT NULL COMMENT '订单ID',
  `goods_id` INT NOT NULL COMMENT '商品ID',
  `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称（冗余）',
  `barcode` VARCHAR(50) DEFAULT NULL COMMENT '条码（冗余）',
  `quantity` INT NOT NULL COMMENT '数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
  PRIMARY KEY (`item_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_goods_id` (`goods_id`),
  CONSTRAINT `fk_soi_order` FOREIGN KEY (`order_id`) REFERENCES `sale_order` (`order_id`),
  CONSTRAINT `fk_soi_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细表';

-- 11. 采购订单表
CREATE TABLE IF NOT EXISTS `purchase_order` (
  `order_id` INT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `supplier_id` INT DEFAULT NULL COMMENT '供应商ID',
  `create_user_id` INT DEFAULT NULL COMMENT '创建人ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `status` TINYINT DEFAULT 1 COMMENT '订单状态（1-待审核，2-已审核，3-已完成，4-已取消）',
  `audit_remark` VARCHAR(200) DEFAULT NULL COMMENT '审核备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_create_user_id` (`create_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- 12. 采购订单明细表
CREATE TABLE IF NOT EXISTS `purchase_order_item` (
  `item_id` INT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` INT NOT NULL COMMENT '订单ID',
  `goods_id` INT NOT NULL COMMENT '商品ID',
  `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称（冗余）',
  `quantity` INT NOT NULL COMMENT '数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
  PRIMARY KEY (`item_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_goods_id` (`goods_id`),
  CONSTRAINT `fk_poi_order` FOREIGN KEY (`order_id`) REFERENCES `purchase_order` (`order_id`),
  CONSTRAINT `fk_poi_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- 13. 入库单表
CREATE TABLE IF NOT EXISTS `inbound_order` (
  `inbound_id` INT NOT NULL AUTO_INCREMENT COMMENT '入库ID',
  `inbound_no` VARCHAR(50) NOT NULL COMMENT '入库单号',
  `purchase_order_id` INT DEFAULT NULL COMMENT '采购订单ID',
  `supplier_id` INT DEFAULT NULL COMMENT '供应商ID',
  `create_user_id` INT DEFAULT NULL COMMENT '操作员ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `status` TINYINT DEFAULT 1 COMMENT '状态（1-待入库，2-已完成）',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `inbound_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`inbound_id`),
  UNIQUE KEY `uk_inbound_no` (`inbound_no`),
  KEY `idx_purchase_order_id` (`purchase_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单表';

-- 14. 入库明细表
CREATE TABLE IF NOT EXISTS `inbound_order_item` (
  `item_id` INT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `inbound_id` INT NOT NULL COMMENT '入库ID',
  `goods_id` INT NOT NULL COMMENT '商品ID',
  `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称（冗余）',
  `quantity` INT NOT NULL COMMENT '数量',
  `unit_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
  `subtotal` DECIMAL(10,2) DEFAULT 0.00 COMMENT '小计',
  PRIMARY KEY (`item_id`),
  KEY `idx_inbound_id` (`inbound_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库明细表';

-- 15. 出库单表
CREATE TABLE IF NOT EXISTS `outbound_order` (
  `outbound_id` INT NOT NULL AUTO_INCREMENT COMMENT '出库ID',
  `outbound_no` VARCHAR(50) NOT NULL COMMENT '出库单号',
  `outbound_type` TINYINT DEFAULT 1 COMMENT '出库类型（1-销售出库，2-调拨出库，3-退货出库）',
  `create_user_id` INT DEFAULT NULL COMMENT '操作员ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `status` TINYINT DEFAULT 1 COMMENT '状态（1-待出库，2-已完成）',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `outbound_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '出库时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`outbound_id`),
  UNIQUE KEY `uk_outbound_no` (`outbound_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单表';

-- 16. 出库明细表
CREATE TABLE IF NOT EXISTS `outbound_order_item` (
  `item_id` INT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `outbound_id` INT NOT NULL COMMENT '出库ID',
  `goods_id` INT NOT NULL COMMENT '商品ID',
  `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称（冗余）',
  `quantity` INT NOT NULL COMMENT '数量',
  `unit_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
  `subtotal` DECIMAL(10,2) DEFAULT 0.00 COMMENT '小计',
  PRIMARY KEY (`item_id`),
  KEY `idx_outbound_id` (`outbound_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库明细表';

-- 17. 库存变动记录表
CREATE TABLE IF NOT EXISTS `stock_log` (
  `log_id` INT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `goods_id` INT NOT NULL COMMENT '商品ID',
  `change_type` TINYINT NOT NULL COMMENT '变动类型（1-入库，2-出库，3-销售，4-调整）',
  `change_quantity` INT NOT NULL COMMENT '变动数量',
  `stock_before` INT NOT NULL COMMENT '变动前库存',
  `stock_after` INT NOT NULL COMMENT '变动后库存',
  `order_no` VARCHAR(50) DEFAULT NULL COMMENT '关联单号',
  `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_goods_id` (`goods_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动记录表';

-- 18. 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
  `log_id` INT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` INT DEFAULT NULL COMMENT '操作用户ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
  `operation_module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
  `operation_type` VARCHAR(20) DEFAULT NULL COMMENT '操作类型',
  `operation_content` VARCHAR(500) DEFAULT NULL COMMENT '操作内容',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

# 3. 插入初始化数据

-- 插入角色数据
INSERT IGNORE INTO `role` (`role_id`, `role_name`, `description`) VALUES
(1, '系统管理员', '拥有系统所有权限'),
(2, '库存管理员', '负责商品采购、入库、库存管理等操作'),
(3, '收银员', '负责前台收银、销售结算、会员积分等操作'),
(4, '报表管理员', '负责销售数据统计、报表生成等操作');

-- 插入管理员用户（密码: 123456，使用BCrypt加密）
INSERT IGNORE INTO `user` (`username`, `password`, `real_name`, `role_id`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1, 1),
('inventory', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '库存管理员', 2, 1),
('cashier', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '收银员', 3, 1),
('report', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '报表管理员', 4, 1);

-- 插入商品分类数据
INSERT IGNORE INTO `category` (`category_id`, `category_name`, `parent_id`, `level`) VALUES
(1, '食品', 0, 1),
(2, '饮料', 0, 1),
(3, '日用品', 0, 1),
(4, '零食', 0, 1),
(5, '水果', 0, 1),
(6, '生鲜', 0, 1);

-- 插入供应商数据
INSERT IGNORE INTO `supplier` (`supplier_name`, `contact_name`, `contact_phone`, `address`) VALUES
('可口可乐公司', '张经理', '13800138001', '北京市朝阳区'),
('康师傅集团', '李经理', '13800138002', '上海市浦东新区'),
('统一企业', '王经理', '13800138003', '广州市天河区'),
('农夫山泉', '刘经理', '13800138004', '杭州市西湖区');

-- 插入商品数据
INSERT IGNORE INTO `goods` (`goods_name`, `category_id`, `barcode`, `price`, `cost_price`, `stock`, `min_stock`, `unit`) VALUES
('可口可乐500ml', 2, '6901234567890', 3.00, 2.20, 500, 50, '瓶'),
('康师傅方便面', 1, '6901234567891', 4.50, 3.20, 300, 30, '袋'),
('乐事薯片', 4, '6901234567892', 8.00, 5.50, 200, 20, '袋'),
('飘柔洗发水', 3, '6901234567893', 35.00, 25.00, 100, 10, '瓶'),
('农夫山泉550ml', 2, '6901234567894', 2.00, 1.30, 600, 60, '瓶'),
('蒙牛纯牛奶', 1, '6901234567895', 6.50, 4.80, 150, 15, '盒'),
('奥利奥饼干', 4, '6901234567896', 12.00, 8.50, 180, 18, '盒'),
('金龙鱼调和油', 1, '6901234567897', 65.00, 48.00, 80, 8, '桶');

-- 插入会员数据
INSERT IGNORE INTO `member` (`member_name`, `phone`, `member_card`, `points`) VALUES
('张三', '13900139001', 'MEM20240001', 1000),
('李四', '13900139002', 'MEM20240002', 2500),
('王五', '13900139003', 'MEM20240003', 500);

# 4. 添加缺失的列（如果表已存在）
ALTER TABLE `inbound_order` ADD COLUMN IF NOT EXISTS `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `outbound_order` ADD COLUMN IF NOT EXISTS `outbound_type` TINYINT DEFAULT 1 COMMENT '出库类型（1-销售出库，2-调拨出库，3-退货出库）';
ALTER TABLE `outbound_order` ADD COLUMN IF NOT EXISTS `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

# 5. 创建数据库用户（可选）
-- CREATE USER IF NOT EXISTS 'supermarket'@'localhost' IDENTIFIED BY 'supermarket123';
-- GRANT ALL PRIVILEGES ON supermarket.* TO 'supermarket'@'localhost';
-- FLUSH PRIVILEGES;

# 6. 优化表结构
OPTIMIZE TABLE `role`;
OPTIMIZE TABLE `user`;
OPTIMIZE TABLE `permission`;
OPTIMIZE TABLE `role_permission`;
OPTIMIZE TABLE `category`;
OPTIMIZE TABLE `supplier`;
OPTIMIZE TABLE `goods`;
OPTIMIZE TABLE `member`;
OPTIMIZE TABLE `sale_order`;
OPTIMIZE TABLE `sale_order_item`;
OPTIMIZE TABLE `purchase_order`;
OPTIMIZE TABLE `purchase_order_item`;
OPTIMIZE TABLE `inbound_order`;
OPTIMIZE TABLE `inbound_order_item`;
OPTIMIZE TABLE `outbound_order`;
OPTIMIZE TABLE `outbound_order_item`;
OPTIMIZE TABLE `stock_log`;
OPTIMIZE TABLE `operation_log`;

# 7. 部署完成
SELECT '数据库部署完成！' AS message;
SELECT '默认账号：admin / 密码：admin123' AS login_info;