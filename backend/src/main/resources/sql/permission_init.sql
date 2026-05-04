-- 添加消费者角色
INSERT INTO `role` (`role_id`, `role_name`, `description`) VALUES
(5, '消费者', '会员和非会员消费者');

-- 插入权限数据
INSERT INTO `permission` (`permission_name`, `permission_key`, `parent_id`, `level`, `sort`) VALUES
('系统管理', 'system', 0, 1, 1),
('用户管理', 'system:user', 1, 2, 1),
('角色管理', 'system:role', 1, 2, 2),
('权限管理', 'system:permission', 1, 2, 3),
('日志管理', 'system:log', 1, 2, 4),
('商品管理', 'goods', 0, 1, 2),
('商品列表', 'goods:list', 6, 2, 1),
('商品添加', 'goods:add', 6, 2, 2),
('商品编辑', 'goods:edit', 6, 2, 3),
('商品删除', 'goods:delete', 6, 2, 4),
('条码管理', 'goods:barcode', 6, 2, 5),
('库存管理', 'stock', 0, 1, 3),
('库存查询', 'stock:query', 12, 2, 1),
('库存预警', 'stock:alert', 12, 2, 2),
('库存调整', 'stock:adjust', 12, 2, 3),
('采购管理', 'purchase', 0, 1, 4),
('采购订单', 'purchase:order', 16, 2, 1),
('采购入库', 'purchase:inbound', 16, 2, 2),
('销售管理', 'sale', 0, 1, 5),
('前台收银', 'sale:cashier', 19, 2, 1),
('销售订单', 'sale:order', 19, 2, 2),
('退货管理', 'sale:return', 19, 2, 3),
('会员管理', 'member', 0, 1, 6),
('会员列表', 'member:list', 23, 2, 1),
('会员添加', 'member:add', 23, 2, 2),
('会员编辑', 'member:edit', 23, 2, 3),
('活动管理', 'activity', 0, 1, 7),
('活动列表', 'activity:list', 27, 2, 1),
('活动添加', 'activity:add', 27, 2, 2),
('活动编辑', 'activity:edit', 27, 2, 3),
('报表管理', 'report', 0, 1, 8),
('销售报表', 'report:sale', 31, 2, 1),
('利润报表', 'report:profit', 31, 2, 2),
('库存报表', 'report:stock', 31, 2, 3);

-- 分配权限给系统管理员（role_id = 1）
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 1, `permission_id` FROM `permission`;

-- 分配权限给库存管理员（role_id = 2）
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 2, `permission_id` FROM `permission` WHERE `permission_key` IN (
    'goods', 'goods:list', 'goods:add', 'goods:edit',
    'stock', 'stock:query', 'stock:alert', 'stock:adjust',
    'purchase', 'purchase:order', 'purchase:inbound'
);

-- 分配权限给收银员（role_id = 3）
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 3, `permission_id` FROM `permission` WHERE `permission_key` IN (
    'sale', 'sale:cashier', 'sale:order',
    'member', 'member:list', 'member:add'
);

-- 分配权限给报表管理员（role_id = 4）
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 4, `permission_id` FROM `permission` WHERE `permission_key` IN (
    'report', 'report:sale', 'report:profit', 'report:stock'
);