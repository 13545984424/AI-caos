-- MySQL doesn't support ADD COLUMN IF NOT EXISTS syntax
-- Please run these ALTER TABLE statements manually if the tables already exist

-- For inbound_order table, add create_time column if it doesn't exist:
-- ALTER TABLE `inbound_order` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- For outbound_order table, add outbound_type and create_time columns if they don't exist:
-- ALTER TABLE `outbound_order` ADD COLUMN `outbound_type` TINYINT DEFAULT 1 COMMENT '出库类型（1-销售出库，2-调拨出库，3-退货出库）';
-- ALTER TABLE `outbound_order` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
