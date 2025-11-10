package com.database.course.service;

import com.database.course.manager.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * 查询服务类 - 实现跨表查询和聚合查询
 * Query Service for JOIN and Aggregate queries
 */
public class QueryService {
    
    private DatabaseManager dbManager;

    public QueryService() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * 查询订单及其明细（JOIN查询）
     */
    public void queryOrderWithItems(Long orderId) {
        String sql = "SELECT o.order_id, o.order_date, o.total_amount, o.status, " +
                    "oi.item_id, oi.product_id, oi.quantity, oi.unit_price, oi.subtotal, " +
                    "p.name as product_name " +
                    "FROM orders o " +
                    "LEFT JOIN order_items oi ON o.order_id = oi.order_id " +
                    "LEFT JOIN products p ON oi.product_id = p.product_id " +
                    "WHERE o.order_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, orderId);
            rs = pstmt.executeQuery();
            
            System.out.println("\n========== 订单详情 ==========");
            boolean first = true;
            while (rs.next()) {
                if (first) {
                    System.out.println("订单ID: " + rs.getLong("order_id"));
                    System.out.println("订单日期: " + rs.getTimestamp("order_date"));
                    System.out.println("订单总额: " + rs.getBigDecimal("total_amount"));
                    System.out.println("订单状态: " + rs.getString("status"));
                    System.out.println("\n订单明细:");
                    first = false;
                }
                System.out.println("  - 商品: " + rs.getString("product_name") + 
                                 ", 数量: " + rs.getInt("quantity") + 
                                 ", 单价: " + rs.getBigDecimal("unit_price") + 
                                 ", 小计: " + rs.getBigDecimal("subtotal"));
            }
            System.out.println("==============================\n");
            
        } catch (SQLException e) {
            System.err.println("查询订单详情失败: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 查询商品及其分类（JOIN查询）
     */
    public void queryProductsWithCategory() {
        String sql = "SELECT p.product_id, p.name as product_name, p.price, " +
                    "c.name as category_name " +
                    "FROM products p " +
                    "INNER JOIN categories c ON p.category_id = c.category_id " +
                    "LIMIT 20";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            System.out.println("\n========== 商品及分类信息 ==========");
            while (rs.next()) {
                System.out.printf("商品ID: %d, 商品名: %s, 价格: %.2f, 分类: %s\n",
                    rs.getLong("product_id"),
                    rs.getString("product_name"),
                    rs.getBigDecimal("price"),
                    rs.getString("category_name"));
            }
            System.out.println("====================================\n");
            
        } catch (SQLException e) {
            System.err.println("查询商品分类失败: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 查询客户订单统计（JOIN + 聚合查询）
     */
    public void queryCustomerOrderStatistics() {
        String sql = "SELECT c.customer_id, c.name, " +
                    "COUNT(o.order_id) as order_count, " +
                    "SUM(o.total_amount) as total_spent, " +
                    "AVG(o.total_amount) as avg_order_amount " +
                    "FROM customers c " +
                    "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                    "GROUP BY c.customer_id, c.name " +
                    "HAVING order_count > 0 " +
                    "ORDER BY total_spent DESC " +
                    "LIMIT 10";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            System.out.println("\n========== 客户消费统计（TOP 10） ==========");
            System.out.printf("%-10s %-15s %-10s %-15s %-15s\n", 
                "客户ID", "客户名", "订单数", "总消费", "平均订单金额");
            System.out.println("----------------------------------------------------------");
            
            while (rs.next()) {
                System.out.printf("%-10d %-15s %-10d %-15.2f %-15.2f\n",
                    rs.getLong("customer_id"),
                    rs.getString("name"),
                    rs.getInt("order_count"),
                    rs.getBigDecimal("total_spent"),
                    rs.getBigDecimal("avg_order_amount"));
            }
            System.out.println("============================================\n");
            
        } catch (SQLException e) {
            System.err.println("查询客户统计失败: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 订单总额统计（聚合查询）
     */
    public Map<String, Object> getOrderStatistics() {
        String sql = "SELECT COUNT(*) as total_orders, " +
                    "SUM(total_amount) as total_revenue, " +
                    "AVG(total_amount) as avg_order_amount, " +
                    "MAX(total_amount) as max_order_amount, " +
                    "MIN(total_amount) as min_order_amount " +
                    "FROM orders";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Object> stats = new HashMap<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                stats.put("total_orders", rs.getInt("total_orders"));
                stats.put("total_revenue", rs.getBigDecimal("total_revenue"));
                stats.put("avg_order_amount", rs.getBigDecimal("avg_order_amount"));
                stats.put("max_order_amount", rs.getBigDecimal("max_order_amount"));
                stats.put("min_order_amount", rs.getBigDecimal("min_order_amount"));
            }
            
            System.out.println("\n========== 订单统计信息 ==========");
            System.out.println("订单总数: " + stats.get("total_orders"));
            System.out.println("总收入: " + stats.get("total_revenue"));
            System.out.println("平均订单金额: " + stats.get("avg_order_amount"));
            System.out.println("最大订单金额: " + stats.get("max_order_amount"));
            System.out.println("最小订单金额: " + stats.get("min_order_amount"));
            System.out.println("==================================\n");
            
        } catch (SQLException e) {
            System.err.println("查询订单统计失败: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        
        return stats;
    }

    /**
     * 商品销量统计（聚合查询）
     */
    public void getProductSalesStatistics() {
        String sql = "SELECT p.product_id, p.name, " +
                    "COUNT(oi.item_id) as sales_count, " +
                    "SUM(oi.quantity) as total_quantity, " +
                    "SUM(oi.subtotal) as total_sales " +
                    "FROM products p " +
                    "LEFT JOIN order_items oi ON p.product_id = oi.product_id " +
                    "GROUP BY p.product_id, p.name " +
                    "HAVING sales_count > 0 " +
                    "ORDER BY total_sales DESC " +
                    "LIMIT 10";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            System.out.println("\n========== 商品销量统计（TOP 10） ==========");
            System.out.printf("%-10s %-20s %-10s %-10s %-15s\n", 
                "商品ID", "商品名", "销售次数", "销售数量", "销售总额");
            System.out.println("---------------------------------------------------------------");
            
            while (rs.next()) {
                System.out.printf("%-10d %-20s %-10d %-10d %-15.2f\n",
                    rs.getLong("product_id"),
                    rs.getString("name"),
                    rs.getInt("sales_count"),
                    rs.getInt("total_quantity"),
                    rs.getBigDecimal("total_sales"));
            }
            System.out.println("================================================\n");
            
        } catch (SQLException e) {
            System.err.println("查询商品销量失败: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 关闭资源
     */
    private void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) dbManager.closeConnection(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
