-- 执行以下SQL语句来修复数据库表结构
-- 请使用MySQL客户端（如Navicat、DBeaver或mysql命令行）执行这些语句

-- 为outbound_order表添加outbound_type列
ALTER TABLE `outbound_order` ADD COLUMN `outbound_type` TINYINT DEFAULT 1 COMMENT '出库类型（1-销售出库，2-调拨出库，3-退货出库）';

-- 为outbound_order表添加create_time列
ALTER TABLE `outbound_order` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- 为inbound_order表添加create_time列
ALTER TABLE `inbound_order` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
