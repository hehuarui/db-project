package com.database.course.dao;

import com.database.course.manager.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 基础DAO类，提供通用的数据库操作方法
 * Base DAO class for common database operations
 */
public abstract class BaseDAO {
    
    protected DatabaseManager dbManager;

    public BaseDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * 执行更新操作（INSERT, UPDATE, DELETE）
     */
    protected int executeUpdate(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // 设置参数
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            return pstmt.executeUpdate();
        } finally {
            closeResources(null, pstmt, conn);
        }
    }

    /**
     * 执行查询操作
     */
    protected ResultSet executeQuery(String sql, Object... params) throws SQLException {
        Connection conn = dbManager.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        // 设置参数
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        
        return pstmt.executeQuery();
    }

    /**
     * 关闭资源
     */
    protected void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) dbManager.closeConnection(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
