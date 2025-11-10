-- 修复 hr_user 权限的 SQL 脚本
-- Fix hr_user Permissions SQL Script

-- 1. 删除已存在的用户（如果有）
DROP USER IF EXISTS 'hr_user'@'%';
DROP USER IF EXISTS 'hr_user'@'localhost';

-- 2. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS ecommerce_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 3. 创建用户（允许从任何主机连接）
CREATE USER 'hr_user'@'%' IDENTIFIED BY 'He20041227@';

-- 4. 创建用户（允许从本地连接）
CREATE USER 'hr_user'@'localhost' IDENTIFIED BY 'He20041227@';

-- 5. 授予所有权限给 hr_user@'%'
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'hr_user'@'%';
GRANT ALL PRIVILEGES ON *.* TO 'hr_user'@'%' WITH GRANT OPTION;

-- 6. 授予所有权限给 hr_user@'localhost'
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'hr_user'@'localhost';
GRANT ALL PRIVILEGES ON *.* TO 'hr_user'@'localhost' WITH GRANT OPTION;

-- 7. 刷新权限
FLUSH PRIVILEGES;

-- 8. 显示用户权限（验证）
SHOW GRANTS FOR 'hr_user'@'%';
SHOW GRANTS FOR 'hr_user'@'localhost';

-- 9. 显示所有用户
SELECT User, Host FROM mysql.user WHERE User = 'hr_user';

-- 10. 完成提示
SELECT '✓ hr_user 用户创建成功，权限已授予！' AS message;
