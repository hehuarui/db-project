package com.database.course.manager;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库管理器
 * Database Manager - 管理数据库连接和DDL操作
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static HikariDataSource dataSource;
    private static DatabaseManager instance;

    private DatabaseManager() {
        initDataSource();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * 初始化数据源
     */
    private void initDataSource() {
        try {
            Properties props = new Properties();
            InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties");
            props.load(input);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));
            config.setDriverClassName(props.getProperty("db.driver"));
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "20")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minimumIdle", "5")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
            config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "600000")));
            config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
            config.setPoolName(props.getProperty("db.pool.poolName", "EcommerceHikariPool"));

            dataSource = new HikariDataSource(config);
            logger.info("数据库连接池初始化成功 - Database connection pool initialized");
        } catch (Exception e) {
            logger.error("数据库连接池初始化失败 - Failed to initialize database connection pool", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取数据库连接
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * 关闭连接
     */
    public void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("关闭连接失败 - Failed to close connection", e);
            }
        }
    }

    /**
     * 创建所有数据表
     */
    public void createTables() {
        logger.info("开始创建数据表 - Creating tables...");
        
        String[] sqls = {
            // 客户表
            "CREATE TABLE IF NOT EXISTS customer (" +
            "customer_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '客户ID'," +
            "name VARCHAR(100) NOT NULL COMMENT '客户姓名'," +
            "email VARCHAR(100) UNIQUE NOT NULL COMMENT '电子邮箱'," +
            "phone VARCHAR(20) COMMENT '联系电话'," +
            "address TEXT COMMENT '地址'," +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "INDEX idx_email (email)," +
            "INDEX idx_name (name)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表'",

            // 商品表
            "CREATE TABLE IF NOT EXISTS product (" +
            "product_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID'," +
            "name VARCHAR(200) NOT NULL COMMENT '商品名称'," +
            "price DECIMAL(10,2) NOT NULL COMMENT '商品价格'," +
            "category_id INT COMMENT '分类ID'," +
            "description TEXT COMMENT '商品描述'," +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "INDEX idx_category (category_id)," +
            "INDEX idx_price (price)," +
            "INDEX idx_name (name)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表'",

            // 订单表
            "CREATE TABLE IF NOT EXISTS `order` (" +
            "order_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID'," +
            "customer_id INT NOT NULL COMMENT '客户ID'," +
            "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间'," +
            "status VARCHAR(20) DEFAULT 'PENDING' COMMENT '订单状态'," +
            "total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '订单总金额'," +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "FOREIGN KEY (customer_id) REFERENCES customer(customer_id)," +
            "INDEX idx_customer (customer_id)," +
            "INDEX idx_date (order_date)," +
            "INDEX idx_status (status)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表'",

            // 订单明细表
            "CREATE TABLE IF NOT EXISTS order_item (" +
            "item_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID'," +
            "order_id INT NOT NULL COMMENT '订单ID'," +
            "product_id INT NOT NULL COMMENT '商品ID'," +
            "quantity INT NOT NULL COMMENT '数量'," +
            "price DECIMAL(10,2) NOT NULL COMMENT '单价'," +
            "subtotal DECIMAL(10,2) NOT NULL COMMENT '小计'," +
            "FOREIGN KEY (order_id) REFERENCES `order`(order_id)," +
            "FOREIGN KEY (product_id) REFERENCES product(product_id)," +
            "INDEX idx_order (order_id)," +
            "INDEX idx_product (product_id)," +
            "INDEX idx_composite (order_id, product_id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表'",

            // 库存表
            "CREATE TABLE IF NOT EXISTS inventory (" +
            "inventory_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID'," +
            "product_id INT UNIQUE NOT NULL COMMENT '商品ID'," +
            "quantity INT NOT NULL DEFAULT 0 COMMENT '库存数量'," +
            "warehouse_location VARCHAR(100) COMMENT '仓库位置'," +
            "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
            "FOREIGN KEY (product_id) REFERENCES product(product_id)," +
            "INDEX idx_product (product_id)," +
            "INDEX idx_quantity (quantity)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表'"
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : sqls) {
                stmt.execute(sql);
            }
            logger.info("数据表创建成功 - Tables created successfully");
        } catch (SQLException e) {
            logger.error("创建数据表失败 - Failed to create tables", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 删除所有数据表
     */
    public void dropTables() {
        logger.info("开始删除数据表 - Dropping tables...");
        
        String[] sqls = {
            "DROP TABLE IF EXISTS order_item",
            "DROP TABLE IF EXISTS inventory",
            "DROP TABLE IF EXISTS `order`",
            "DROP TABLE IF EXISTS product",
            "DROP TABLE IF EXISTS customer"
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : sqls) {
                stmt.execute(sql);
            }
            logger.info("数据表删除成功 - Tables dropped successfully");
        } catch (SQLException e) {
            logger.error("删除数据表失败 - Failed to drop tables", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 关闭数据源
     */
    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("数据库连接池已关闭 - Database connection pool closed");
        }
    }
}
