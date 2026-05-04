-- Purchase and Inventory Test Data Generation Script
-- Execute the following SQL statements to generate test data

USE supermarket;

-- 1. Generate purchase order data
INSERT INTO `purchase_order` (`order_no`, `supplier_id`, `create_user_id`, `total_amount`, `status`, `audit_remark`) VALUES
('PO20240001', 1, 2, 1500.00, 3, 'Approved'),
('PO20240002', 2, 2, 2250.00, 3, 'Approved'),
('PO20240003', 3, 2, 1600.00, 2, 'Auditing'),
('PO20240004', 4, 2, 1200.00, 1, 'Pending');

-- 2. Generate purchase order item data
INSERT INTO `purchase_order_item` (`order_id`, `goods_id`, `goods_name`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 'Coca-Cola 500ml', 500, 2.20, 1100.00),
(1, 5, 'Nongfu Spring 550ml', 300, 1.30, 390.00),
(2, 2, 'Master Kong Instant Noodles', 500, 3.20, 1600.00),
(2, 6, 'Mengniu Pure Milk', 100, 4.80, 480.00),
(3, 3, 'Lay\'s Potato Chips', 200, 5.50, 1100.00),
(3, 7, 'Oreo Biscuits', 100, 8.50, 850.00),
(4, 4, 'Rejoice Shampoo', 40, 25.00, 1000.00),
(4, 8, 'Golden Arowana Cooking Oil', 5, 48.00, 240.00);

-- 3. Generate inbound order data
INSERT INTO `inbound_order` (`inbound_no`, `purchase_order_id`, `supplier_id`, `create_user_id`, `total_amount`, `status`, `remark`) VALUES
('IN20240001', 1, 1, 2, 1490.00, 2, 'Normal inbound'),
('IN20240002', 2, 2, 2, 2080.00, 2, 'Normal inbound'),
('IN20240003', 3, 3, 2, 1950.00, 1, 'Pending inbound');

-- 4. Generate inbound order item data
INSERT INTO `inbound_order_item` (`inbound_id`, `goods_id`, `goods_name`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 'Coca-Cola 500ml', 500, 2.20, 1100.00),
(1, 5, 'Nongfu Spring 550ml', 300, 1.30, 390.00),
(2, 2, 'Master Kong Instant Noodles', 500, 3.20, 1600.00),
(2, 6, 'Mengniu Pure Milk', 100, 4.80, 480.00),
(3, 3, 'Lay\'s Potato Chips', 200, 5.50, 1100.00),
(3, 7, 'Oreo Biscuits', 100, 8.50, 850.00);

-- 5. Generate outbound order data
INSERT INTO `outbound_order` (`outbound_no`, `outbound_type`, `create_user_id`, `total_amount`, `status`, `remark`) VALUES
('OUT20240001', 1, 3, 210.00, 2, 'Sales outbound'),
('OUT20240002', 1, 3, 155.00, 2, 'Sales outbound'),
('OUT20240003', 3, 2, 45.00, 1, 'Return outbound');

-- 6. Generate outbound order item data
INSERT INTO `outbound_order_item` (`outbound_id`, `goods_id`, `goods_name`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 'Coca-Cola 500ml', 50, 3.00, 150.00),
(1, 5, 'Nongfu Spring 550ml', 30, 2.00, 60.00),
(2, 2, 'Master Kong Instant Noodles', 20, 4.50, 90.00),
(2, 6, 'Mengniu Pure Milk', 10, 6.50, 65.00),
(3, 3, 'Lay\'s Potato Chips', 5, 8.00, 40.00),
(3, 7, 'Oreo Biscuits', 1, 12.00, 12.00);

-- 7. Generate stock log data
INSERT INTO `stock_log` (`goods_id`, `change_type`, `change_quantity`, `stock_before`, `stock_after`, `order_no`, `remark`) VALUES
(1, 1, 500, 500, 1000, 'IN20240001', 'Purchase inbound'),
(5, 1, 300, 600, 900, 'IN20240001', 'Purchase inbound'),
(2, 1, 500, 300, 800, 'IN20240002', 'Purchase inbound'),
(6, 1, 100, 150, 250, 'IN20240002', 'Purchase inbound'),
(1, 2, 50, 1000, 950, 'OUT20240001', 'Sales outbound'),
(5, 2, 30, 900, 870, 'OUT20240001', 'Sales outbound'),
(2, 2, 20, 800, 780, 'OUT20240002', 'Sales outbound'),
(6, 2, 10, 250, 240, 'OUT20240002', 'Sales outbound'),
(3, 2, 5, 200, 195, 'OUT20240003', 'Return outbound'),
(7, 2, 1, 180, 179, 'OUT20240003', 'Return outbound');

-- 8. Update goods stock data
UPDATE `goods` SET `stock` = 950 WHERE `goods_id` = 1;
UPDATE `goods` SET `stock` = 780 WHERE `goods_id` = 2;
UPDATE `goods` SET `stock` = 195 WHERE `goods_id` = 3;
UPDATE `goods` SET `stock` = 100 WHERE `goods_id` = 4;
UPDATE `goods` SET `stock` = 870 WHERE `goods_id` = 5;
UPDATE `goods` SET `stock` = 240 WHERE `goods_id` = 6;
UPDATE `goods` SET `stock` = 179 WHERE `goods_id` = 7;
UPDATE `goods` SET `stock` = 80 WHERE `goods_id` = 8;

-- 9. Generate sale order data (for outbound关联)
INSERT INTO `sale_order` (`order_no`, `cashier_id`, `member_id`, `total_amount`, `discount_amount`, `actual_amount`, `payment_method`, `points_used`, `points_earned`, `remark`) VALUES
('SO20240001', 3, 1, 210.00, 10.00, 200.00, 1, 0, 20, 'Cash payment'),
('SO20240002', 3, 2, 155.00, 5.00, 150.00, 3, 50, 15, 'WeChat payment');

-- 10. Generate sale order item data
INSERT INTO `sale_order_item` (`order_id`, `goods_id`, `goods_name`, `barcode`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 'Coca-Cola 500ml', '6901234567890', 50, 3.00, 150.00),
(1, 5, 'Nongfu Spring 550ml', '6901234567894', 30, 2.00, 60.00),
(2, 2, 'Master Kong Instant Noodles', '6901234567891', 20, 4.50, 90.00),
(2, 6, 'Mengniu Pure Milk', '6901234567895', 10, 6.50, 65.00);

SELECT 'Purchase and inventory test data generation completed!' AS result;
