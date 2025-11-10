-- 创建 hr_user 用户的 SQL 脚本
-- Create hr_user SQL Script

-- 创建用户（如果不存在）
CREATE USER IF NOT EXISTS 'hr_user'@'%' IDENTIFIED BY 'He20041227@';

-- 授予 ecommerce_db 数据库的所有权限
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'hr_user'@'%';

-- 刷新权限
FLUSH PRIVILEGES;

-- 显示用户权限（验证）
SHOW GRANTS FOR 'hr_user'@'%';

-- 完成提示
SELECT '✓ hr_user 用户创建成功！' AS message;
