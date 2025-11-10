package com.database.course.web;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

/**
 * Web服务器启动类
 * Web Server Launcher
 */
public class WebServer {
    
    private static final int PORT = 8080;
    private Server server;

    public void start() throws Exception {
        server = new Server(PORT);
        
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);
        
        // 设置静态资源目录
        context.setResourceBase("src/main/webapp");
        
        // 添加默认Servlet处理静态文件
        ServletHolder defaultServlet = new ServletHolder("default", DefaultServlet.class);
        defaultServlet.setInitParameter("dirAllowed", "true");
        context.addServlet(defaultServlet, "/");
        
        // 添加API Servlet
        context.addServlet(new ServletHolder(new CustomerServlet()), "/api/customers");
        
        server.start();
        
        System.out.println("========================================");
        System.out.println("   Web服务器已启动");
        System.out.println("   访问地址: http://localhost:" + PORT);
        System.out.println("========================================");
        
        server.join();
    }

    public void stop() throws Exception {
        if (server != null) {
            server.stop();
        }
    }

    public static void main(String[] args) {
        try {
            WebServer webServer = new WebServer();
            webServer.start();
        } catch (Exception e) {
            System.err.println("Web服务器启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
