# 电商订单管理系统 - 数据库系统课程项目

## 项目简介

这是一个基于Java和MySQL的电商订单管理系统，实现了完整的数据库操作功能，包括：

- 数据库表的创建和删除
- 数据的增删改查（CRUD）操作
- 跨表关联查询（JOIN）
- 事务管理（ACID特性）
- 索引优化
- 多用户并发访问
- 性能监控和统计

## 技术栈

- **编程语言**: Java 11
- **数据库**: MySQL 8.0
- **连接方式**: JDBC
- **连接池**: HikariCP
- **构建工具**: Maven
- **日志框架**: SLF4J + Logback
- **部署环境**: WSL2 Ubuntu 24.04

## 项目结构

```
ecommerce-system/
├── src/
│   ├── main/
│   │   ├── java/com/database/course/
│   │   │   ├── entity/          # 实体类
│   │   │   ├── dao/              # 数据访问层
│   │   │   ├── manager/          # 管理器类
│   │   │   ├── util/             # 工具类
│   │   │   └── Main.java         # 主程序
│   │   └── resources/
│   │       ├── database.properties  # 数据库配置
│   │       └── logback.xml          # 日志配置
│   └── test/                     # 测试代码
├── docs/                         # 文档目录
│   ├── 部署文档.md
│   ├── 使用说明.md
│   └── 项目报告.md
├── logs/                         # 日志目录
├── pom.xml                       # Maven配置
└── README.md                     # 本文件
```

## 数据库设计

### ER图

系统包含5个核心数据表：

1. **Customer (客户表)** - 存储客户信息
2. **Product (商品表)** - 存储商品信息
3. **Order (订单表)** - 存储订单信息
4. **OrderItem (订单明细表)** - 存储订单商品明细
5. **Inventory (库存表)** - 存储商品库存信息

### 关系说明

- Customer : Order = 1 : N （一个客户可以有多个订单）
- Order : OrderItem = 1 : N （一个订单包含多个商品明细）
- Product : OrderItem = 1 : N （一个商品可以在多个订单中）
- Product : Inventory = 1 : 1 （一个商品对应一个库存记录）

## 快速开始

### 1. 环境准备

确保已安装：

- Windows 10/11 with WSL2
- Ubuntu 24.04 (在WSL2中)
- Java JDK 11+
- Maven 3.6+
- MySQL 8.0+

### 2. 安装MySQL（在WSL2中）

```bash
# 更新系统
sudo apt update

# 安装MySQL
sudo apt install mysql-server -y

# 启动MySQL
sudo service mysql start

# 初始化数据库（使用data目录下的脚本）
cd ../data
mysql -u root -p < init_database.sql
mysql -u root -p < create_hr_user.sql
```

### 3. 配置项目

编辑 `code/src/main/resources/database.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/ecommerce_db?useSSL=false&serverTimezone=Asia/Shanghai
db.username=hr_user
db.password=He20041227@
```

### 4. 编译和运行

```bash
# 进入code目录
cd ../code

# 使用启动脚本（推荐）
chmod +x start.sh
./start.sh

# 或手动编译运行
mvn clean compile
mvn exec:java -Dexec.mainClass="com.database.course.Main"
```

## 功能演示

### 1. 创建数据表

系统会自动创建5个数据表，包含主键、外键和索引。

### 2. 插入测试数据

系统会生成100,000+条测试数据：

- 10,000 条客户数据
- 5,000 条商品数据
- 30,000 条订单数据
- 80,000 条订单明细数据
- 5,000 条库存数据

### 3. 查询操作

- 单表查询
- 多表JOIN查询
- 条件查询和排序
- 分页查询

### 4. 事务演示

演示场景：

- 创建订单（同时插入订单和订单明细）
- 库存扣减（保证数据一致性）
- 事务回滚（模拟错误场景）

### 5. 性能测试

对比测试：

- 单条插入 vs 批量插入
- 有索引查询 vs 无索引查询
- 简单查询 vs 复杂JOIN查询

### 6. 并发测试

模拟多用户并发访问：

- 10个并发用户
- 50个并发用户
- 100个并发用户

## 性能指标

基于测试环境的性能数据：

| 操作类型   | 数据量     | 执行时间   | 吞吐量       |
| ------ | ------- | ------ | --------- |
| 单条插入   | 1,000   | ~2秒    | 500 TPS   |
| 批量插入   | 10,000  | ~5秒    | 2,000 TPS |
| 索引查询   | 100,000 | <10ms  | -         |
| 无索引查询  | 100,000 | ~500ms | -         |
| JOIN查询 | 10,000  | ~100ms | -         |

## 文档

详细文档请查看 `docs/` 目录：

- [部署文档](docs/部署文档.md) - 详细的安装和配置步骤
- [使用说明](docs/使用说明.md) - 功能使用指南
- [项目报告](docs/项目报告.md) - 完整的项目报告

## 常见问题

### Q1: MySQL连接失败？

**A**: 检查MySQL服务是否启动：

```bash
sudo service mysql status
sudo service mysql start
```

### Q2: 编译错误？

**A**: 确保Java和Maven版本正确：

```bash
java -version  # 应该是11或更高
mvn -version   # 应该是3.6或更高
```

### Q3: 中文乱码？

**A**: 确保数据库使用UTF-8编码：

```sql
ALTER DATABASE ecommerce_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 作者信息

- **课程**: 数据库系统
- **学期**: 2023级
- **项目**: 作业1 - 关系型数据库应用

## 许可证

本项目仅用于教学目的。

---

**最后更新**: 2024年12月
