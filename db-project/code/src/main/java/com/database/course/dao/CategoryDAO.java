package com.database.course.dao;

import com.database.course.entity.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品分类数据访问对象
 * Category Data Access Object
 */
public class CategoryDAO extends BaseDAO {

    /**
     * 插入分类
     */
    public Integer insert(Category category) throws SQLException {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            
            pstmt.executeUpdate();
            
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return null;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 根据ID查询分类
     */
    public Category findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE category_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCategory(rs);
            }
            return null;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 查询所有分类
     */
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT * FROM categories ORDER BY category_id";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Category> categories = new ArrayList<>();
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            return categories;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 更新分类
     */
    public int update(Category category) throws SQLException {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE category_id = ?";
        return executeUpdate(sql, category.getName(), category.getDescription(), category.getCategoryId());
    }

    /**
     * 删除分类
     */
    public int delete(Integer id) throws SQLException {
        String sql = "DELETE FROM categories WHERE category_id = ?";
        return executeUpdate(sql, id);
    }

    /**
     * 将ResultSet映射为Category对象
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setCategoryId(rs.getInt("category_id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setCreateTime(rs.getTimestamp("created_at"));
        return category;
    }
}
