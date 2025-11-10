package com.database.course.dao;

import com.database.course.entity.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 客户数据访问对象
 * Customer Data Access Object
 */
public class CustomerDAO extends BaseDAO {

    /**
     * 插入客户
     */
    public Long insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (name, email, phone, address) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getEmail());
            pstmt.setString(3, customer.getPhone());
            pstmt.setString(4, customer.getAddress());
            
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
     * 根据ID查询客户
     */
    public Customer findById(Long id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
            return null;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 查询所有客户
     */
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT * FROM customers ORDER BY customer_id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Customer> customers = new ArrayList<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            return customers;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 更新客户
     */
    public int update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET name = ?, email = ?, phone = ?, address = ? WHERE customer_id = ?";
        return executeUpdate(sql, customer.getName(), customer.getEmail(), 
                           customer.getPhone(), customer.getAddress(), customer.getCustomerId());
    }

    /**
     * 删除客户
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        return executeUpdate(sql, id);
    }

    /**
     * 级联删除客户（先删除关联的订单和订单明细）
     */
    public int deleteWithOrders(Long id) throws SQLException {
        Connection conn = null;
        
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            
            // 1. 删除订单明细
            String deleteItemsSql = "DELETE FROM order_items WHERE order_id IN " +
                                   "(SELECT order_id FROM orders WHERE customer_id = ?)";
            try (var pstmt = conn.prepareStatement(deleteItemsSql)) {
                pstmt.setLong(1, id);
                pstmt.executeUpdate();
            }
            
            // 2. 删除订单
            String deleteOrdersSql = "DELETE FROM orders WHERE customer_id = ?";
            try (var pstmt = conn.prepareStatement(deleteOrdersSql)) {
                pstmt.setLong(1, id);
                pstmt.executeUpdate();
            }
            
            // 3. 删除客户
            String deleteCustomerSql = "DELETE FROM customers WHERE customer_id = ?";
            int rows;
            try (var pstmt = conn.prepareStatement(deleteCustomerSql)) {
                pstmt.setLong(1, id);
                rows = pstmt.executeUpdate();
            }
            
            conn.commit();
            return rows;
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                dbManager.closeConnection(conn);
            }
        }
    }

    /**
     * 批量插入客户
     */
    public void batchInsert(List<Customer> customers) throws SQLException {
        String sql = "INSERT INTO customers (name, email, phone, address) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            pstmt = conn.prepareStatement(sql);
            
            for (Customer customer : customers) {
                pstmt.setString(1, customer.getName());
                pstmt.setString(2, customer.getEmail());
                pstmt.setString(3, customer.getPhone());
                pstmt.setString(4, customer.getAddress());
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
     * 将ResultSet映射为Customer对象
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getLong("customer_id"));
        customer.setName(rs.getString("name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        customer.setCreateTime(rs.getTimestamp("created_at"));
        return customer;
    }
}
