package com.database.course.manager;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 表管理类 - 负责创建和删除数据库表
 * Table Manager for DDL operations
 */
public class TableManager {
    
    private DatabaseManager dbManager;

    public TableManager() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * 创建所有表
     */
    public void createAllTables() {
        System.out.println("开始创建数据库表...");
        
        try {
            createCustomersTable();
            createCategoriesTable();
            createProductsTable();
            createOrdersTable();
            createOrderItemsTable();
            
            System.out.println("所有表创建成功！");
            
        } catch (SQLException e) {
            System.err.println("创建表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 创建客户表
     */
    private void createCustomersTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS customers (" +
                    "customer_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '客户ID'," +
                    "name VARCHAR(100) NOT NULL COMMENT '客户姓名'," +
                    "email VARCHAR(100) NOT NULL UNIQUE COMMENT '电子邮件'," +
                    "phone VARCHAR(20) COMMENT '联系电话'," +
                    "address VARCHAR(255) COMMENT '地址'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "INDEX idx_name (name)," +
                    "INDEX idx_email (email)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表'";
        
        executeSQL(sql);
        System.out.println("✓ 客户表创建成功");
    }

    /**
     * 创建分类表
     */
    private void createCategoriesTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS categories (" +
                    "category_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID'," +
                    "name VARCHAR(50) NOT NULL COMMENT '分类名称'," +
                    "description TEXT COMMENT '分类描述'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表'";
        
        executeSQL(sql);
        System.out.println("✓ 分类表创建成功");
    }

    /**
     * 创建商品表
     */
    private void createProductsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS products (" +
                    "product_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID'," +
                    "category_id INT NOT NULL COMMENT '分类ID'," +
                    "name VARCHAR(200) NOT NULL COMMENT '商品名称'," +
                    "description TEXT COMMENT '商品描述'," +
                    "price DECIMAL(10,2) NOT NULL COMMENT '价格'," +
                    "stock INT DEFAULT 0 COMMENT '库存数量'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "FOREIGN KEY (category_id) REFERENCES categories(category_id)," +
                    "INDEX idx_category (category_id)," +
                    "INDEX idx_name (name)," +
                    "INDEX idx_price (price)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表'";
        
        executeSQL(sql);
        System.out.println("✓ 商品表创建成功");
    }

    /**
     * 创建订单表
     */
    private void createOrdersTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS orders (" +
                    "order_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID'," +
                    "customer_id BIGINT NOT NULL COMMENT '客户ID'," +
                    "order_date DATETIME NOT NULL COMMENT '订单日期'," +
                    "total_amount DECIMAL(12,2) NOT NULL COMMENT '订单总额'," +
                    "status VARCHAR(20) DEFAULT 'PENDING' COMMENT '订单状态'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "FOREIGN KEY (customer_id) REFERENCES customers(customer_id)," +
                    "INDEX idx_customer (customer_id)," +
                    "INDEX idx_order_date (order_date)," +
                    "INDEX idx_status (status)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表'";
        
        executeSQL(sql);
        System.out.println("✓ 订单表创建成功");
    }

    /**
     * 创建订单明细表
     */
    private void createOrderItemsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS order_items (" +
                    "item_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '明细ID'," +
                    "order_id BIGINT NOT NULL COMMENT '订单ID'," +
                    "product_id BIGINT NOT NULL COMMENT '商品ID'," +
                    "quantity INT NOT NULL COMMENT '数量'," +
                    "unit_price DECIMAL(10,2) NOT NULL COMMENT '单价'," +
                    "subtotal DECIMAL(12,2) NOT NULL COMMENT '小计'," +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE," +
                    "FOREIGN KEY (product_id) REFERENCES products(product_id)," +
                    "INDEX idx_order (order_id)," +
                    "INDEX idx_product (product_id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表'";
        
        executeSQL(sql);
        System.out.println("✓ 订单明细表创建成功");
    }

    /**
     * 删除所有表
     */
    public void dropAllTables() {
        System.out.println("开始删除数据库表...");
        
        try {
            // 按照外键依赖关系的逆序删除
            dropTable("order_items");
            dropTable("orders");
            dropTable("products");
            dropTable("categories");
            dropTable("customers");
            
            System.out.println("所有表删除成功！");
            
        } catch (SQLException e) {
            System.err.println("删除表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 删除指定表
     */
    private void dropTable(String tableName) throws SQLException {
        String sql = "DROP TABLE IF EXISTS " + tableName;
        executeSQL(sql);
        System.out.println("✓ 表 " + tableName + " 删除成功");
    }

    /**
     * 执行SQL语句
     */
    private void executeSQL(String sql) throws SQLException {
        Connection conn = null;
        Statement stmt = null;
        
        try {
            conn = dbManager.getConnection();
            stmt = conn.createStatement();
            stmt.execute(sql);
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) dbManager.closeConnection(conn);
        }
    }

    /**
     * 显示所有表
     */
    public void showTables() {
        String sql = "SHOW TABLES";
        Connection conn = null;
        Statement stmt = null;
        
        try {
            conn = dbManager.getConnection();
            stmt = conn.createStatement();
            var rs = stmt.executeQuery(sql);
            
            System.out.println("\n========== 数据库表列表 ==========");
            while (rs.next()) {
                System.out.println("- " + rs.getString(1));
            }
            System.out.println("==================================\n");
            
            rs.close();
            
        } catch (SQLException e) {
            System.err.println("查询表列表失败: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) dbManager.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
