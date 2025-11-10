package com.database.course.service;

import com.database.course.manager.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * 性能测试类
 * Performance Testing
 */
public class PerformanceTest {
    
    private DatabaseManager dbManager;

    public PerformanceTest() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * 索引性能对比测试
     */
    public void testIndexPerformance() {
        System.out.println("\n========== 索引性能对比测试 ==========");
        
        try {
            // 测试有索引的查询
            long startTime = System.currentTimeMillis();
            queryWithIndex();
            long endTime = System.currentTimeMillis();
            long withIndexTime = endTime - startTime;
            
            System.out.println("有索引查询耗时: " + withIndexTime + " ms");
            
            // 测试无索引的查询（使用不同的查询条件）
            startTime = System.currentTimeMillis();
            queryWithoutIndex();
            endTime = System.currentTimeMillis();
            long withoutIndexTime = endTime - startTime;
            
            System.out.println("无索引查询耗时: " + withoutIndexTime + " ms");
            
            // 性能提升比例
            if (withoutIndexTime > 0) {
                double improvement = ((double)(withoutIndexTime - withIndexTime) / withoutIndexTime) * 100;
                System.out.printf("性能提升: %.2f%%\n", improvement);
            }
            
        } catch (Exception e) {
            System.err.println("索引性能测试失败: " + e.getMessage());
        }
        
        System.out.println("======================================\n");
    }

    /**
     * 有索引的查询（使用主键）
     */
    private void queryWithIndex() throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // 执行1000次查询
            for (int i = 1; i <= 1000; i++) {
                pstmt.setInt(1, i);
                rs = pstmt.executeQuery();
                if (rs != null) rs.close();
            }
            
        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) dbManager.closeConnection(conn);
        }
    }

    /**
     * 无索引的查询（使用描述字段）
     */
    private void queryWithoutIndex() throws SQLException {
        String sql = "SELECT * FROM products WHERE description LIKE ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // 执行1000次查询
            for (int i = 1; i <= 1000; i++) {
                pstmt.setString(1, "%商品" + i + "%");
                rs = pstmt.executeQuery();
                if (rs != null) rs.close();
            }
            
        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) dbManager.closeConnection(conn);
        }
    }

    /**
     * 并发访问测试
     */
    public void testConcurrentAccess(int threadCount) {
        System.out.println("\n========== 并发访问测试 ==========");
        System.out.println("并发线程数: " + threadCount);
        
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<TestResult>> futures = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        // 提交并发任务
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i + 1;
            Future<TestResult> future = executor.submit(() -> performDatabaseOperations(threadId));
            futures.add(future);
        }
        
        // 等待所有任务完成并收集结果
        List<TestResult> results = new ArrayList<>();
        for (Future<TestResult> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                System.err.println("获取测试结果失败: " + e.getMessage());
            }
        }
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // 关闭线程池
        executor.shutdown();
        
        // 统计结果
        printConcurrencyResults(results, totalTime);
        
        System.out.println("==================================\n");
    }

    /**
     * 执行数据库操作
     */
    private TestResult performDatabaseOperations(int threadId) {
        TestResult result = new TestResult(threadId);
        long startTime = System.currentTimeMillis();
        
        try {
            // 执行100次查询操作
            for (int i = 0; i < 100; i++) {
                queryProducts();
                result.incrementSuccessCount();
            }
            
        } catch (Exception e) {
            result.incrementFailureCount();
            System.err.println("线程 " + threadId + " 执行失败: " + e.getMessage());
        }
        
        long endTime = System.currentTimeMillis();
        result.setResponseTime(endTime - startTime);
        
        return result;
    }

    /**
     * 查询商品
     */
    private void queryProducts() throws SQLException {
        String sql = "SELECT * FROM products LIMIT 10";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbManager.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                // 处理结果
            }
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) dbManager.closeConnection(conn);
        }
    }

    /**
     * 打印并发测试结果
     */
    private void printConcurrencyResults(List<TestResult> results, long totalTime) {
        System.out.println("\n测试结果:");
        System.out.println("总耗时: " + totalTime + " ms");
        
        int totalSuccess = 0;
        int totalFailure = 0;
        long totalResponseTime = 0;
        
        for (TestResult result : results) {
            totalSuccess += result.getSuccessCount();
            totalFailure += result.getFailureCount();
            totalResponseTime += result.getResponseTime();
            
            System.out.printf("线程 %d: 成功 %d 次, 失败 %d 次, 响应时间 %d ms\n",
                result.getThreadId(),
                result.getSuccessCount(),
                result.getFailureCount(),
                result.getResponseTime());
        }
        
        System.out.println("\n汇总统计:");
        System.out.println("总成功次数: " + totalSuccess);
        System.out.println("总失败次数: " + totalFailure);
        System.out.println("平均响应时间: " + (totalResponseTime / results.size()) + " ms");
        System.out.println("吞吐量: " + (totalSuccess * 1000.0 / totalTime) + " 次/秒");
    }

    /**
     * 测试结果类
     */
    private static class TestResult {
        private int threadId;
        private int successCount;
        private int failureCount;
        private long responseTime;

        public TestResult(int threadId) {
            this.threadId = threadId;
            this.successCount = 0;
            this.failureCount = 0;
        }

        public int getThreadId() {
            return threadId;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public void incrementSuccessCount() {
            this.successCount++;
        }

        public int getFailureCount() {
            return failureCount;
        }

        public void incrementFailureCount() {
            this.failureCount++;
        }

        public long getResponseTime() {
            return responseTime;
        }

        public void setResponseTime(long responseTime) {
            this.responseTime = responseTime;
        }
    }
}
