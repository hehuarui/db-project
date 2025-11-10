-- 修复外键约束 - 设置为级联删除
-- Fix Foreign Key Constraints - Set CASCADE DELETE

USE ecommerce_db;

-- 1. 删除现有的外键约束
ALTER TABLE orders DROP FOREIGN KEY orders_ibfk_1;

-- 2. 重新添加外键约束，设置为级联删除
ALTER TABLE orders 
ADD CONSTRAINT orders_ibfk_1 
FOREIGN KEY (customer_id) REFERENCES customers(customer_id) 
ON DELETE CASCADE;

-- 3. 验证外键约束
SELECT 
    CONSTRAINT_NAME,
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME,
    DELETE_RULE
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'ecommerce_db' 
AND CONSTRAINT_NAME = 'orders_ibfk_1';

SELECT '✓ 外键约束已修改为级联删除！' AS message;
SELECT '现在删除客户时，会自动删除其关联的订单和订单明细' AS info;
