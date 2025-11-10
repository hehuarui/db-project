package com.database.course.service;

import com.database.course.dao.*;
import com.database.course.entity.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 测试数据生成器
 * Test Data Generator
 */
public class DataGenerator {
    
    private CustomerDAO customerDAO;
    private CategoryDAO categoryDAO;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;
    private Random random;

    public DataGenerator() {
        this.customerDAO = new CustomerDAO();
        this.categoryDAO = new CategoryDAO();
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();
        this.orderItemDAO = new OrderItemDAO();
        this.random = new Random();
    }

    /**
     * 生成所有测试数据（100,000+条）
     */
    public void generateAllData() {
        try {
            System.out.println("开始生成测试数据...");
            
            // 1. 生成分类数据
            System.out.println("生成分类数据...");
            generateCategories();
            
            // 2. 生成客户数据（10,000条）
            System.out.println("生成客户数据...");
            generateCustomers(10000);
            
            // 3. 生成商品数据（1,000条）
            System.out.println("生成商品数据...");
            generateProducts(1000);
            
            // 4. 生成订单数据（30,000条）
            System.out.println("生成订单数据...");
            generateOrders(30000);
            
            // 5. 生成订单明细数据（100,000条）
            System.out.println("生成订单明细数据...");
            generateOrderItems(100000);
            
            System.out.println("测试数据生成完成！");
            
        } catch (Exception e) {
            System.err.println("生成测试数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 生成分类数据
     */
    private void generateCategories() throws Exception {
        String[] categories = {
            "电子产品", "服装鞋帽", "食品饮料", "家居用品", "图书音像",
            "运动户外", "美妆个护", "母婴用品", "汽车用品", "办公文具"
        };
        
        for (String name : categories) {
            Category category = new Category(name, name + "类商品");
            categoryDAO.insert(category);
        }
    }

    /**
     * 生成客户数据
     */
    public void generateCustomers(int count) throws Exception {
        List<Customer> customers = new ArrayList<>();
        
        for (int i = 1; i <= count; i++) {
            Customer customer = new Customer();
            customer.setName("客户" + i);
            customer.setEmail("customer" + i + "@example.com");
            customer.setPhone("138" + String.format("%08d", i));
            customer.setAddress("地址" + i);
            customers.add(customer);
            
            // 每1000条批量插入一次
            if (i % 1000 == 0) {
                customerDAO.batchInsert(customers);
                customers.clear();
                System.out.println("已生成 " + i + " 条客户数据");
            }
        }
        
        // 插入剩余数据
        if (!customers.isEmpty()) {
            customerDAO.batchInsert(customers);
        }
    }

    /**
     * 生成商品数据
     */
    public void generateProducts(int count) throws Exception {
        List<Product> products = new ArrayList<>();
        String[] prefixes = {"高级", "豪华", "经典", "时尚", "实用", "精品", "优质", "特价"};
        
        for (int i = 1; i <= count; i++) {
            Product product = new Product();
            product.setName(prefixes[random.nextInt(prefixes.length)] + "商品" + i);
            product.setCategoryId((i % 10) + 1); // 分类ID 1-10
            product.setDescription("这是商品" + i + "的详细描述");
            product.setPrice(new BigDecimal(random.nextInt(9900) + 100).divide(new BigDecimal(100))); // 1-100元
            products.add(product);
            
            // 每500条批量插入一次
            if (i % 500 == 0) {
                productDAO.batchInsert(products);
                products.clear();
                System.out.println("已生成 " + i + " 条商品数据");
            }
        }
        
        // 插入剩余数据
        if (!products.isEmpty()) {
            productDAO.batchInsert(products);
        }
    }

    /**
     * 生成订单数据
     */
    public void generateOrders(int count) throws Exception {
        List<Order> orders = new ArrayList<>();
        String[] statuses = {"PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"};
        
        for (int i = 1; i <= count; i++) {
            Order order = new Order();
            order.setCustomerId((long) (random.nextInt(10000) + 1)); // 客户ID 1-10000
            order.setOrderDate(new Timestamp(System.currentTimeMillis() - random.nextInt(365) * 24 * 60 * 60 * 1000L));
            order.setTotalAmount(new BigDecimal(random.nextInt(99000) + 1000).divide(new BigDecimal(100))); // 10-1000元
            order.setStatus(statuses[random.nextInt(statuses.length)]);
            orders.add(order);
            
            // 每1000条批量插入一次
            if (i % 1000 == 0) {
                orderDAO.batchInsert(orders);
                orders.clear();
                System.out.println("已生成 " + i + " 条订单数据");
            }
        }
        
        // 插入剩余数据
        if (!orders.isEmpty()) {
            orderDAO.batchInsert(orders);
        }
    }

    /**
     * 生成订单明细数据
     */
    public void generateOrderItems(int count) throws Exception {
        List<OrderItem> items = new ArrayList<>();
        
        for (int i = 1; i <= count; i++) {
            OrderItem item = new OrderItem();
            item.setOrderId((long) (random.nextInt(30000) + 1)); // 订单ID 1-30000
            item.setProductId((long) (random.nextInt(1000) + 1)); // 商品ID 1-1000
            item.setQuantity(random.nextInt(5) + 1); // 数量 1-5
            BigDecimal unitPrice = new BigDecimal(random.nextInt(9900) + 100).divide(new BigDecimal(100));
            item.setUnitPrice(unitPrice);
            item.setSubtotal(unitPrice.multiply(new BigDecimal(item.getQuantity())));
            items.add(item);
            
            // 每2000条批量插入一次
            if (i % 2000 == 0) {
                orderItemDAO.batchInsert(items);
                items.clear();
                System.out.println("已生成 " + i + " 条订单明细数据");
            }
        }
        
        // 插入剩余数据
        if (!items.isEmpty()) {
            orderItemDAO.batchInsert(items);
        }
    }
}
