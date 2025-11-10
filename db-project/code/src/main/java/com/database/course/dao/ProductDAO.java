package com.database.course.dao;

import com.database.course.entity.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品数据访问对象
 * Product Data Access Object
 */
public class ProductDAO extends BaseDAO {

    /**
     * 插入商品
     */
    public Long insert(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, category_id, description, price, stock) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, product.getName());
            pstmt.setInt(2, product.getCategoryId());
            pstmt.setString(3, product.getDescription());
            pstmt.setBigDecimal(4, product.getPrice());
            pstmt.setInt(5, 100); // 默认库存
            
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
     * 根据ID查询商品
     */
    public Product findById(Long id) throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
            return null;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 根据分类查询商品
     */
    public List<Product> findByCategory(Integer categoryId) throws SQLException {
        String sql = "SELECT * FROM products WHERE category_id = ? ORDER BY product_id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            return products;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 查询所有商品
     */
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT * FROM products ORDER BY product_id LIMIT 100";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            return products;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 更新商品
     */
    public int update(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, category_id = ?, description = ?, price = ? WHERE product_id = ?";
        return executeUpdate(sql, product.getName(), product.getCategoryId(), 
                           product.getDescription(), product.getPrice(), product.getProductId());
    }

    /**
     * 删除商品
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        return executeUpdate(sql, id);
    }

    /**
     * 批量插入商品
     */
    public void batchInsert(List<Product> products) throws SQLException {
        String sql = "INSERT INTO products (name, category_id, description, price, stock) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            pstmt = conn.prepareStatement(sql);
            
            for (Product product : products) {
                pstmt.setString(1, product.getName());
                pstmt.setInt(2, product.getCategoryId());
                pstmt.setString(3, product.getDescription());
                pstmt.setBigDecimal(4, product.getPrice());
                pstmt.setInt(5, 100);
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
     * 将ResultSet映射为Product对象
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getLong("product_id"));
        product.setName(rs.getString("name"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setCreateTime(rs.getTimestamp("created_at"));
        return product;
    }
}
