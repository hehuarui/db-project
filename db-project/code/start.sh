#!/bin/bash

# ============================================
# 电商订单管理系统 - 快速启动脚本
# Ecommerce System - Quick Start Script
# ============================================

echo "=========================================="
echo "电商订单管理系统 - 启动脚本"
echo "Ecommerce Order Management System"
echo "=========================================="
echo ""

# 检查MySQL服务
echo "1. 检查MySQL服务状态..."
if sudo service mysql status > /dev/null 2>&1; then
    echo "   ✓ MySQL服务正在运行"
else
    echo "   ✗ MySQL服务未运行，正在启动..."
    sudo service mysql start
    sleep 2
    if sudo service mysql status > /dev/null 2>&1; then
        echo "   ✓ MySQL服务启动成功"
    else
        echo "   ✗ MySQL服务启动失败，请手动检查"
        exit 1
    fi
fi

# 检查Java
echo ""
echo "2. 检查Java环境..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    echo "   ✓ Java版本: $JAVA_VERSION"
else
    echo "   ✗ 未找到Java，请先安装JDK 11或更高版本"
    exit 1
fi

# 检查Maven
echo ""
echo "3. 检查Maven环境..."
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version | head -n 1)
    echo "   ✓ $MVN_VERSION"
else
    echo "   ✗ 未找到Maven，请先安装Maven"
    exit 1
fi

# 编译项目
echo ""
echo "4. 编译项目..."
mvn clean compile -q
if [ $? -eq 0 ]; then
    echo "   ✓ 项目编译成功"
else
    echo "   ✗ 项目编译失败"
    exit 1
fi

# 打包项目
echo ""
echo "5. 打包项目..."
mvn package -q -DskipTests
if [ $? -eq 0 ]; then
    echo "   ✓ 项目打包成功"
else
    echo "   ✗ 项目打包失败"
    exit 1
fi

# 运行项目
echo ""
echo "6. 启动应用程序..."
echo "=========================================="
echo ""

java -jar target/ecommerce-system-1.0.0-jar-with-dependencies.jar

echo ""
echo "=========================================="
echo "应用程序已退出"
echo "=========================================="
