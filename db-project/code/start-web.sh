#!/bin/bash

echo "=========================================="
echo "  电商数据库系统 - Web服务器启动脚本"
echo "=========================================="

# 检查MySQL是否运行
echo "检查MySQL服务..."
if ! sudo service mysql status > /dev/null 2>&1; then
    echo "启动MySQL服务..."
    sudo service mysql start
fi

# 编译项目
echo "编译项目..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "编译失败！"
    exit 1
fi

# 启动Web服务器
echo "启动Web服务器..."
echo ""
mvn exec:java -Dexec.mainClass="com.database.course.web.WebServer"
