package com.database.course.service;

import com.database.course.dao.OrderDAO;
import com.database.course.dao.OrderItemDAO;
import com.database.course.entity.Order;
import com.database.course.entity.OrderItem;
import com.database.course.manager.DatabaseManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 事务管理服务
 * Transaction Management Service
 */
public class TransactionService {
    
    private DatabaseManager dbManager;
    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;

    public TransactionService() {
        this.dbManager = DatabaseManager.getInstance();
        this.orderDAO = new OrderDAO();
        this.orderItemDAO = new OrderItemDAO();
    }

    /**
     * 创建订单（事务操作）
     * 同时插入订单和订单明细，保证数据一致性
     */
    public boolean createOrderWithItems(Order order, List<OrderItem> items) {
        Connection conn = null;
        
        try {
            // 获取连接并开启事务
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            
            System.out.println("开始事务：创建订单...");
            
            // 1. 插入订单
            Long orderId = orderDAO.insert(order);
            if (orderId == null) {
                throw new SQLException("插入订单失败");
            }
            System.out.println("订单创建成功，订单ID: " + orderId);
            
            // 2. 设置订单明细的订单ID
            for (OrderItem item : items) {
                item.setOrderId(orderId);
            }
            
            // 3. 批量插入订单明细
            orderItemDAO.batchInsert(items);
            System.out.println("订单明细创建成功，共 " + items.size() + " 条");
            
            // 4. 提交事务
            conn.commit();
            System.out.println("事务提交成功！");
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("事务执行失败: " + e.getMessage());
            
            // 回滚事务
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("事务已回滚");
                } catch (SQLException ex) {
                    System.err.println("回滚失败: " + ex.getMessage());
                }
            }
            return false;
            
        } finally {
            // 恢复自动提交并关闭连接
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    dbManager.closeConnection(conn);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 取消订单（事务操作）
     * 删除订单及其所有明细
     */
    public boolean cancelOrder(Long orderId) {
        Connection conn = null;
        
        try {
            // 获取连接并开启事务
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            
            System.out.println("开始事务：取消订单...");
            
            // 1. 删除订单明细
            int itemsDeleted = orderItemDAO.deleteByOrderId(orderId);
            System.out.println("删除订单明细 " + itemsDeleted + " 条");
            
            // 2. 删除订单
            int ordersDeleted = orderDAO.delete(orderId);
            if (ordersDeleted == 0) {
                throw new SQLException("订单不存在或已被删除");
            }
            System.out.println("订单删除成功");
            
            // 3. 提交事务
            conn.commit();
            System.out.println("事务提交成功！");
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("事务执行失败: " + e.getMessage());
            
            // 回滚事务
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("事务已回滚");
                } catch (SQLException ex) {
                    System.err.println("回滚失败: " + ex.getMessage());
                }
            }
            return false;
            
        } finally {
            // 恢复自动提交并关闭连接
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    dbManager.closeConnection(conn);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 演示事务回滚
     * 模拟转账场景：从账户A转账到账户B
     */
    public void demonstrateTransactionRollback() {
        Connection conn = null;
        
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);
            
            System.out.println("\n========== 事务回滚演示 ==========");
            System.out.println("模拟场景：转账操作");
            
            // 模拟操作1：扣除账户A的金额
            System.out.println("步骤1：从账户A扣除100元");
            
            // 模拟操作2：增加账户B的金额
            System.out.println("步骤2：向账户B增加100元");
            
            // 模拟异常情况
            System.out.println("步骤3：发生异常！");
            throw new SQLException("模拟异常：网络中断");
            
        } catch (SQLException e) {
            System.err.println("错误: " + e.getMessage());
            
            // 回滚事务
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("事务已回滚，所有操作已撤销");
                    System.out.println("账户A和账户B的余额保持不变");
                } catch (SQLException ex) {
                    System.err.println("回滚失败: " + ex.getMessage());
                }
            }
            
        } finally {
            System.out.println("==================================\n");
            
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    dbManager.closeConnection(conn);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
