package com.database.course.dao;

import com.database.course.entity.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单数据访问对象
 * Order Data Access Object
 */
public class OrderDAO extends BaseDAO {

    /**
     * 插入订单
     */
    public Long insert(Order order) throws SQLException {
        String sql = "INSERT INTO orders (customer_id, order_date, total_amount, status) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setLong(1, order.getCustomerId());
            pstmt.setTimestamp(2, order.getOrderDate());
            pstmt.setBigDecimal(3, order.getTotalAmount());
            pstmt.setString(4, order.getStatus());
            
            pstmt.executeUpdate();
            
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return null;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 根据ID查询订单
     */
    public Order findById(Long id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
            return null;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 根据客户ID查询订单
     */
    public List<Order> findByCustomer(Long customerId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY order_date DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, customerId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
            return orders;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 查询所有订单
     */
    public List<Order> findAll() throws SQLException {
        String sql = "SELECT * FROM orders ORDER BY order_date DESC LIMIT 100";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
            return orders;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 更新订单
     */
    public int update(Order order) throws SQLException {
        String sql = "UPDATE orders SET customer_id = ?, order_date = ?, total_amount = ?, status = ? WHERE order_id = ?";
        return executeUpdate(sql, order.getCustomerId(), order.getOrderDate(), 
                           order.getTotalAmount(), order.getStatus(), order.getOrderId());
    }

    /**
     * 删除订单
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        return executeUpdate(sql, id);
    }

    /**
     * 批量插入订单
     */
    public void batchInsert(List<Order> orders) throws SQLException {
        String sql = "INSERT INTO orders (customer_id, order_date, total_amount, status) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            pstmt = conn.prepareStatement(sql);
            
            for (Order order : orders) {
                pstmt.setLong(1, order.getCustomerId());
                pstmt.setTimestamp(2, order.getOrderDate());
                pstmt.setBigDecimal(3, order.getTotalAmount());
                pstmt.setString(4, order.getStatus());
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
            closeResources(null, pstmt, conn);
        }
    }

    /**
     * 将ResultSet映射为Order对象
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getLong("order_id"));
        order.setCustomerId(rs.getLong("customer_id"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setCreateTime(rs.getTimestamp("created_at"));
        return order;
    }
}
