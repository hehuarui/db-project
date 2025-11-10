-- ============================================
-- 电商订单管理系统 - 数据库初始化脚本
-- Ecommerce Order Management System - Database Initialization Script
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ecommerce_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE ecommerce_db;

-- 创建用户并授权
CREATE USER IF NOT EXISTS 'hr_user'@'%' IDENTIFIED BY 'He20041227@';
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'hr_user'@'%';
FLUSH PRIVILEGES;

-- ============================================
-- 1. 客户表 (Customer Table)
-- ============================================
CREATE TABLE IF NOT EXISTS customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '客户ID',
    name VARCHAR(100) NOT NULL COMMENT '客户姓名',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '电子邮箱',
    phone VARCHAR(20) COMMENT '联系电话',
    address TEXT COMMENT '地址',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_email (email),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- ============================================
-- 2. 商品表 (Product Table)
-- ============================================
CREATE TABLE IF NOT EXISTS product (
    product_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    category_id INT COMMENT '分类ID',
    description TEXT COMMENT '商品描述',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_category (category_id),
    INDEX idx_price (price),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ============================================
-- 3. 订单表 (Order Table)
-- ============================================
CREATE TABLE IF NOT EXISTS `order` (
    order_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    customer_id INT NOT NULL COMMENT '客户ID',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '订单状态',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '订单总金额',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    INDEX idx_customer (customer_id),
    INDEX idx_date (order_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================
-- 4. 订单明细表 (Order Item Table)
-- ============================================
CREATE TABLE IF NOT EXISTS order_item (
    item_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id INT NOT NULL COMMENT '订单ID',
    product_id INT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '数量',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计',
    FOREIGN KEY (order_id) REFERENCES `order`(order_id),
    FOREIGN KEY (product_id) REFERENCES product(product_id),
    INDEX idx_order (order_id),
    INDEX idx_product (product_id),
    INDEX idx_composite (order_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ============================================
-- 5. 库存表 (Inventory Table)
-- ============================================
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    product_id INT UNIQUE NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    warehouse_location VARCHAR(100) COMMENT '仓库位置',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (product_id) REFERENCES product(product_id),
    INDEX idx_product (product_id),
    INDEX idx_quantity (quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- ============================================
-- 查看创建的表
-- ============================================
SHOW TABLES;

-- 查看表结构
DESCRIBE customer;
DESCRIBE product;
DESCRIBE `order`;
DESCRIBE order_item;
DESCRIBE inventory;

-- ============================================
-- 插入示例数据
-- ============================================

-- 插入客户数据
INSERT INTO customer (name, email, phone, address) VALUES
('张三', 'zhangsan@example.com', '13800138000', '北京市朝阳区'),
('李四', 'lisi@example.com', '13800138001', '上海市浦东新区'),
('王五', 'wangwu@example.com', '13800138002', '广州市天河区'),
('赵六', 'zhaoliu@example.com', '13800138003', '深圳市南山区'),
('钱七', 'qianqi@example.com', '13800138004', '杭州市西湖区');

-- 插入商品数据
INSERT INTO product (name, price, category_id, description) VALUES
('iPhone 15 Pro', 7999.00, 1, '苹果最新旗舰手机'),
('MacBook Pro', 12999.00, 1, '专业笔记本电脑'),
('AirPods Pro', 1999.00, 1, '主动降噪耳机'),
('iPad Air', 4799.00, 1, '轻薄平板电脑'),
('Apple Watch', 2999.00, 1, '智能手表');

-- 插入库存数据
INSERT INTO inventory (product_id, quantity, warehouse_location) VALUES
(1, 500, '北京仓库'),
(2, 300, '上海仓库'),
(3, 1000, '广州仓库'),
(4, 400, '深圳仓库'),
(5, 600, '杭州仓库');

-- 插入订单数据
INSERT INTO `order` (customer_id, status, total_amount) VALUES
(1, 'COMPLETED', 9998.00),
(2, 'PENDING', 12999.00),
(3, 'SHIPPED', 6798.00),
(4, 'COMPLETED', 4799.00),
(5, 'PENDING', 2999.00);

-- 插入订单明细数据
INSERT INTO order_item (order_id, product_id, quantity, price, subtotal) VALUES
(1, 1, 1, 7999.00, 7999.00),
(1, 3, 1, 1999.00, 1999.00),
(2, 2, 1, 12999.00, 12999.00),
(3, 1, 1, 7999.00, 7999.00),
(4, 4, 1, 4799.00, 4799.00),
(5, 5, 1, 2999.00, 2999.00);

-- ============================================
-- 验证数据
-- ============================================
SELECT '客户数据' AS '表名', COUNT(*) AS '记录数' FROM customer
UNION ALL
SELECT '商品数据', COUNT(*) FROM product
UNION ALL
SELECT '订单数据', COUNT(*) FROM `order`
UNION ALL
SELECT '订单明细', COUNT(*) FROM order_item
UNION ALL
SELECT '库存数据', COUNT(*) FROM inventory;

-- ============================================
-- 测试JOIN查询
-- ============================================
SELECT 
    o.order_id AS '订单ID',
    c.name AS '客户姓名',
    o.order_date AS '下单时间',
    o.status AS '订单状态',
    o.total_amount AS '订单金额'
FROM `order` o
JOIN customer c ON o.customer_id = c.customer_id
ORDER BY o.order_date DESC
LIMIT 10;

-- ============================================
-- 完成
-- ============================================
SELECT '数据库初始化完成！' AS 'Status';
