package com.database.course;

import com.database.course.dao.*;
import com.database.course.entity.*;
import com.database.course.manager.DatabaseManager;
import com.database.course.manager.TableManager;
import com.database.course.service.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 电商数据库系统主程序
 * E-Commerce Database System Main Application
 */
public class Main {
    
    private static Scanner scanner = new Scanner(System.in);
    private static TableManager tableManager = new TableManager();
    private static DataGenerator dataGenerator = new DataGenerator();
    private static QueryService queryService = new QueryService();
    private static TransactionService transactionService = new TransactionService();
    private static PerformanceTest performanceTest = new PerformanceTest();
    
    private static CustomerDAO customerDAO = new CustomerDAO();
    private static ProductDAO productDAO = new ProductDAO();
    private static OrderDAO orderDAO = new OrderDAO();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   电商数据库系统 - 2023级数据库课程");
        System.out.println("========================================\n");
        
        // 测试数据库连接
        if (!testConnection()) {
            System.err.println("数据库连接失败，程序退出");
            return;
        }
        
        // 显示主菜单
        showMainMenu();
    }

    /**
     * 测试数据库连接
     */
    private static boolean testConnection() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            var conn = dbManager.getConnection();
            System.out.println("✓ 数据库连接成功");
            dbManager.closeConnection(conn);
            return true;
        } catch (Exception e) {
            System.err.println("✗ 数据库连接失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 显示主菜单
     */
    private static void showMainMenu() {
        while (true) {
            System.out.println("\n========== 主菜单 ==========");
            System.out.println("1. 表管理");
            System.out.println("2. 数据操作");
            System.out.println("3. 查询功能");
            System.out.println("4. 事务演示");
            System.out.println("5. 性能测试");
            System.out.println("6. 生成测试数据");
            System.out.println("0. 退出系统");
            System.out.println("============================");
            System.out.print("请选择功能: ");
            
            int choice = getIntInput();
            
            switch (choice) {
                case 1:
                    tableManagementMenu();
                    break;
                case 2:
                    dataOperationMenu();
                    break;
                case 3:
                    queryMenu();
                    break;
                case 4:
                    transactionMenu();
                    break;
                case 5:
                    performanceMenu();
                    break;
                case 6:
                    generateTestData();
                    break;
                case 0:
                    System.out.println("感谢使用，再见！");
                    System.exit(0);
                default:
                    System.out.println("无效选择，请重试");
            }
        }
    }

    /**
     * 表管理菜单
     */
    private static void tableManagementMenu() {
        System.out.println("\n========== 表管理 ==========");
        System.out.println("1. 创建所有表");
        System.out.println("2. 删除所有表");
        System.out.println("3. 查看表列表");
        System.out.println("0. 返回主菜单");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                tableManager.createAllTables();
                break;
            case 2:
                System.out.print("确认删除所有表？(yes/no): ");
                String confirm = scanner.nextLine();
                if ("yes".equalsIgnoreCase(confirm)) {
                    tableManager.dropAllTables();
                }
                break;
            case 3:
                tableManager.showTables();
                break;
        }
    }

    /**
     * 数据操作菜单
     */
    private static void dataOperationMenu() {
        System.out.println("\n========== 数据操作 ==========");
        System.out.println("1. 插入客户");
        System.out.println("2. 查询客户");
        System.out.println("3. 更新客户");
        System.out.println("4. 删除客户");
        System.out.println("5. 插入商品");
        System.out.println("6. 查询商品");
        System.out.println("0. 返回主菜单");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        
        try {
            switch (choice) {
                case 1:
                    insertCustomer();
                    break;
                case 2:
                    queryCustomer();
                    break;
                case 3:
                    updateCustomer();
                    break;
                case 4:
                    deleteCustomer();
                    break;
                case 5:
                    insertProduct();
                    break;
                case 6:
                    queryProducts();
                    break;
            }
        } catch (Exception e) {
            System.err.println("操作失败: " + e.getMessage());
        }
    }

    /**
     * 查询功能菜单
     */
    private static void queryMenu() {
        System.out.println("\n========== 查询功能 ==========");
        System.out.println("1. 查询订单详情（JOIN查询）");
        System.out.println("2. 查询商品及分类（JOIN查询）");
        System.out.println("3. 客户订单统计（聚合查询）");
        System.out.println("4. 订单总额统计（聚合查询）");
        System.out.println("5. 商品销量统计（聚合查询）");
        System.out.println("0. 返回主菜单");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                System.out.print("请输入订单ID: ");
                Long orderId = getLongInput();
                queryService.queryOrderWithItems(orderId);
                break;
            case 2:
                queryService.queryProductsWithCategory();
                break;
            case 3:
                queryService.queryCustomerOrderStatistics();
                break;
            case 4:
                queryService.getOrderStatistics();
                break;
            case 5:
                queryService.getProductSalesStatistics();
                break;
        }
    }

    /**
     * 事务演示菜单
     */
    private static void transactionMenu() {
        System.out.println("\n========== 事务演示 ==========");
        System.out.println("1. 创建订单（事务提交）");
        System.out.println("2. 取消订单（事务提交）");
        System.out.println("3. 事务回滚演示");
        System.out.println("0. 返回主菜单");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                createOrderDemo();
                break;
            case 2:
                System.out.print("请输入要取消的订单ID: ");
                Long orderId = getLongInput();
                transactionService.cancelOrder(orderId);
                break;
            case 3:
                transactionService.demonstrateTransactionRollback();
                break;
        }
    }

    /**
     * 性能测试菜单
     */
    private static void performanceMenu() {
        System.out.println("\n========== 性能测试 ==========");
        System.out.println("1. 索引性能对比");
        System.out.println("2. 并发访问测试（3个线程）");
        System.out.println("3. 并发访问测试（5个线程）");
        System.out.println("4. 并发访问测试（10个线程）");
        System.out.println("0. 返回主菜单");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                performanceTest.testIndexPerformance();
                break;
            case 2:
                performanceTest.testConcurrentAccess(3);
                break;
            case 3:
                performanceTest.testConcurrentAccess(5);
                break;
            case 4:
                performanceTest.testConcurrentAccess(10);
                break;
        }
    }

    /**
     * 生成测试数据
     */
    private static void generateTestData() {
        System.out.print("确认生成100,000+条测试数据？这可能需要几分钟时间。(yes/no): ");
        String confirm = scanner.nextLine();
        if ("yes".equalsIgnoreCase(confirm)) {
            long startTime = System.currentTimeMillis();
            dataGenerator.generateAllData();
            long endTime = System.currentTimeMillis();
            System.out.println("数据生成完成，耗时: " + (endTime - startTime) / 1000 + " 秒");
        }
    }

    // ========== 辅助方法 ==========

    private static void insertCustomer() throws Exception {
        System.out.print("姓名: ");
        String name = scanner.nextLine();
        System.out.print("邮箱: ");
        String email = scanner.nextLine();
        System.out.print("电话: ");
        String phone = scanner.nextLine();
        System.out.print("地址: ");
        String address = scanner.nextLine();
        
        Customer customer = new Customer(name, email, phone, address);
        Long id = customerDAO.insert(customer);
        System.out.println("客户创建成功，ID: " + id);
    }

    private static void queryCustomer() throws Exception {
        System.out.print("请输入客户ID: ");
        Long id = getLongInput();
        Customer customer = customerDAO.findById(id);
        if (customer != null) {
            System.out.println(customer);
        } else {
            System.out.println("客户不存在");
        }
    }

    private static void updateCustomer() throws Exception {
        System.out.print("请输入客户ID: ");
        Long id = getLongInput();
        Customer customer = customerDAO.findById(id);
        if (customer == null) {
            System.out.println("客户不存在");
            return;
        }
        
        System.out.print("新姓名 (留空保持不变): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) customer.setName(name);
        
        System.out.print("新电话 (留空保持不变): ");
        String phone = scanner.nextLine();
        if (!phone.isEmpty()) customer.setPhone(phone);
        
        customerDAO.update(customer);
        System.out.println("客户更新成功");
    }

    private static void deleteCustomer() throws Exception {
        System.out.print("请输入客户ID: ");
        Long id = getLongInput();
        int rows = customerDAO.delete(id);
        if (rows > 0) {
            System.out.println("客户删除成功");
        } else {
            System.out.println("客户不存在");
        }
    }

    private static void insertProduct() throws Exception {
        System.out.print("商品名称: ");
        String name = scanner.nextLine();
        System.out.print("分类ID: ");
        Integer categoryId = getIntInput();
        System.out.print("价格: ");
        BigDecimal price = new BigDecimal(scanner.nextLine());
        System.out.print("描述: ");
        String description = scanner.nextLine();
        
        Product product = new Product(name, price, categoryId, description);
        Long id = productDAO.insert(product);
        System.out.println("商品创建成功，ID: " + id);
    }

    private static void queryProducts() throws Exception {
        List<Product> products = productDAO.findAll();
        System.out.println("\n商品列表（前100条）:");
        for (Product product : products) {
            System.out.println(product);
        }
    }

    private static void createOrderDemo() {
        try {
            // 创建订单
            Order order = new Order();
            order.setCustomerId(1L);
            order.setOrderDate(new Timestamp(System.currentTimeMillis()));
            order.setTotalAmount(new BigDecimal("299.99"));
            order.setStatus("PENDING");
            
            // 创建订单明细
            List<OrderItem> items = new ArrayList<>();
            OrderItem item1 = new OrderItem(null, 1L, 2, new BigDecimal("99.99"));
            OrderItem item2 = new OrderItem(null, 2L, 1, new BigDecimal("100.01"));
            items.add(item1);
            items.add(item2);
            
            // 执行事务
            boolean success = transactionService.createOrderWithItems(order, items);
            if (success) {
                System.out.println("订单创建成功！");
            } else {
                System.out.println("订单创建失败！");
            }
        } catch (Exception e) {
            System.err.println("创建订单失败: " + e.getMessage());
        }
    }

    private static int getIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static Long getLongInput() {
        try {
            return Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}
