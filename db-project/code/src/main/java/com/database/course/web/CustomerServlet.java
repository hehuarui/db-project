package com.database.course.web;

import com.database.course.dao.CustomerDAO;
import com.database.course.entity.Customer;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户API Servlet
 * Customer API Servlet
 */
public class CustomerServlet extends HttpServlet {
    
    private CustomerDAO customerDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        this.customerDAO = new CustomerDAO();
        this.gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        // 设置响应类型和编码
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        try {
            String action = req.getParameter("action");
            
            if ("list".equals(action) || action == null) {
                // 获取所有客户
                List<Customer> customers = customerDAO.findAll();
                String json = gson.toJson(customers);
                resp.getWriter().write(json);
                
            } else if ("get".equals(action)) {
                // 获取单个客户
                Long id = Long.parseLong(req.getParameter("id"));
                Customer customer = customerDAO.findById(id);
                
                if (customer != null) {
                    String json = gson.toJson(customer);
                    resp.getWriter().write(json);
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\":\"客户不存在\"}");
                }
                
            } else if ("count".equals(action)) {
                // 获取客户总数
                List<Customer> customers = customerDAO.findAll();
                Map<String, Object> result = new HashMap<>();
                result.put("count", customers.size());
                resp.getWriter().write(gson.toJson(result));
            }
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(error));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        try {
            // 读取请求体
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = req.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            // 解析JSON
            Customer customer = gson.fromJson(sb.toString(), Customer.class);
            
            // 插入数据库
            Long id = customerDAO.insert(customer);
            customer.setCustomerId(id);
            
            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("id", id);
            result.put("customer", customer);
            resp.getWriter().write(gson.toJson(result));
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(error));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        
        try {
            Long id = Long.parseLong(req.getParameter("id"));
            
            // 使用级联删除方法（会先删除关联的订单和订单明细）
            int rows = customerDAO.deleteWithOrders(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", rows > 0);
            result.put("deleted", rows);
            result.put("message", "客户及其关联的订单已删除");
            resp.getWriter().write(gson.toJson(result));
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(error));
            e.printStackTrace();
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        // 处理CORS预检请求
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
