-- Add image_url column to goods table
ALTER TABLE `supermarket`.`goods` ADD COLUMN `image_url` VARCHAR(255) COMMENT '商品图片URL' AFTER `status`;
