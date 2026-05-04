-- 活动表
CREATE TABLE IF NOT EXISTS `activity` (
  `activity_id` INT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `activity_name` VARCHAR(100) NOT NULL COMMENT '活动名称',
  `activity_type` VARCHAR(20) NOT NULL COMMENT '活动类型（discount-折扣, points-积分加倍, gift-赠品）',
  `discount_value` DECIMAL(10,2) DEFAULT NULL COMMENT '折扣值或积分倍数',
  `threshold` DECIMAL(10,2) DEFAULT NULL COMMENT '使用门槛金额',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '活动描述',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（1-启用，0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 初始化活动数据
INSERT INTO `activity` (`activity_name`, `activity_type`, `discount_value`, `threshold`, `start_time`, `end_time`, `description`, `status`) VALUES
('全场8折', 'discount', 0.80, 100.00, '2024-01-01 00:00:00', '2025-12-31 23:59:59', '消费满100元享8折优惠', 1),
('双倍积分', 'points', 2.00, 0.00, '2024-01-01 00:00:00', '2025-12-31 23:59:59', '所有消费双倍积分', 1),
('新人注册送积分', 'points', 100.00, 0.00, '2024-01-01 00:00:00', '2025-12-31 23:59:59', '新会员注册送100积分', 1);