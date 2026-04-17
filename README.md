# 公司库管微信小程序 (Warehouse WMS)

## 项目概述

一套完整的企业仓库管理系统，包含 **Java Spring Boot 后端** 和 **微信小程序前端**，支持入库、出库、盘点、调拨四大核心业务，以及数据导入导出（Excel/CSV/PDF）和三级角色权限控制。

---

## 技术架构

### 后端

| 层级 | 技术 | 说明 |
|------|------|------|
| 框架 | Spring Boot 3.2 | Java 17, 高性能 Web 框架 |
| ORM | MyBatis-Plus 3.5 | 简化 CRUD, 内置分页 |
| 数据库 | MySQL 8.0 | InnoDB 引擎, utf8mb4 字符集 |
| 连接池 | HikariCP | Spring Boot 内置高性能连接池 |
| 认证 | JWT (jjwt 0.12) | 无状态 Token 认证 |
| 加密 | BCrypt | Spring Security Crypto |
| Excel | EasyExcel 3.3 | 阿里巴巴高性能 Excel 处理 |
| PDF | iText 5.5 | 支持中文 PDF 导出 |
| CSV | OpenCSV 5.9 | CSV 格式导入导出 |

### 前端 (微信小程序)

| 模块 | 说明 |
|------|------|
| 网络请求 | 统一封装, 自动携带 Token, 自动刷新, 错误处理 |
| 角色权限 | 前端按钮级权限控制 |
| 分页加载 | 上拉加载更多, 下拉刷新 |
| 文件操作 | 导入(上传Excel), 导出(下载并打开文件) |

---

## 项目结构

```
warehouse-wms/
├── backend/                          # Java 后端
│   ├── pom.xml                       # Maven 依赖配置
│   └── src/main/
│       ├── java/com/warehouse/
│       │   ├── WarehouseApplication.java   # 启动类
│       │   ├── config/               # 配置类
│       │   │   ├── MyBatisPlusConfig.java  # 分页插件
│       │   │   └── WebConfig.java          # CORS + 拦截器注册
│       │   ├── controller/           # REST API 控制器
│       │   │   ├── AuthController.java     # 登录/注册/刷新Token
│       │   │   ├── UserController.java     # 用户管理(管理员)
│       │   │   ├── ProductController.java  # 商品 CRUD
│       │   │   ├── InboundController.java  # 入库管理
│       │   │   ├── OutboundController.java # 出库管理
│       │   │   ├── InventoryCheckController.java  # 盘点管理
│       │   │   ├── TransferController.java # 调拨管理
│       │   │   ├── StockController.java    # 库存查询+预警
│       │   │   ├── DashboardController.java# 首页统计
│       │   │   └── DataController.java     # 数据导入导出
│       │   ├── entity/               # 数据库实体 (9张表)
│       │   ├── mapper/               # MyBatis-Plus Mapper
│       │   ├── service/              # 业务逻辑层
│       │   ├── dto/                  # 请求/响应数据传输对象
│       │   ├── util/                 # JWT工具 + 单号生成器
│       │   ├── interceptor/          # JWT认证拦截器 + 权限注解
│       │   └── exception/            # 全局异常处理
│       └── resources/
│           ├── application.yml       # 应用配置
│           └── sql/init.sql          # 数据库初始化脚本
│
└── miniprogram/                      # 微信小程序前端
    ├── app.js / app.json / app.wxss  # 全局配置与样式
    ├── project.config.json           # 小程序项目配置
    ├── utils/
    │   ├── request.js                # 网络请求封装
    │   └── util.js                   # 工具函数
    ├── static/                       # tabBar 图标
    └── pages/
        ├── login/                    # 登录页
        ├── register/                 # 注册页
        ├── index/                    # 首页仪表盘
        ├── product/list/ + add/      # 商品管理
        ├── inbound/list/ + add/      # 入库管理
        ├── outbound/list/ + add/     # 出库管理
        ├── inventory/list/ + check/  # 盘点管理
        ├── transfer/list/ + add/     # 调拨管理
        ├── export/                   # 数据导入导出
        └── user/                     # 个人中心
```

---

## 安全设计

### 认证安全
- **BCrypt 密码加密**: 不可逆 hash, 自带盐值, 抗彩虹表攻击
- **JWT Token**: 无状态认证, 24小时过期, 7天刷新Token
- **HMAC-SHA256 签名**: 256位密钥签名, 防Token篡改

### 权限控制
| 角色 | 权限说明 |
|------|---------|
| ADMIN (管理员) | 全部功能 + 用户管理 + 角色分配 + 盘点调整库存 |
| KEEPER (仓管员) | 入库/出库/盘点/调拨/商品管理操作 |
| VIEWER (查看者) | 只读浏览所有数据, 无操作权限 |

- 后端: `@RequireRole` 注解 + `AuthInterceptor` 拦截器实现接口级权限
- 前端: 根据角色动态显示/隐藏操作按钮

### 数据安全
- **参数化查询**: MyBatis-Plus 防 SQL 注入
- **输入校验**: `@Valid` + `@Pattern` 后端参数严格校验
- **事务保护**: `@Transactional` 保证库存操作的原子性
- **原子库存更新**: SQL 层面 `quantity + delta >= 0` 条件更新, 防并发超卖
- **全局异常处理**: 屏蔽系统内部错误信息, 防信息泄露

### 运行性能
- **HikariCP 连接池**: 高性能数据库连接复用
- **数据库索引**: 所有查询字段已建立合理索引
- **分页查询**: 限制单次最大 500 条, 防大数据量查询
- **小程序懒加载**: `lazyCodeLoading` 按需加载组件

---

## 部署指南

### 1. 环境准备

```bash
# 服务器要求
Java 17+
MySQL 8.0+
Maven 3.8+
```

### 2. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source /path/to/backend/src/main/resources/sql/init.sql

# 创建专用数据库用户 (生产环境必须)
CREATE USER 'warehouse_user'@'localhost' IDENTIFIED BY 'YourStrongPassword!';
GRANT SELECT, INSERT, UPDATE, DELETE ON warehouse_wms.* TO 'warehouse_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 后端配置

编辑 `backend/src/main/resources/application.yml`:

```yaml
# 修改数据库连接信息
spring:
  datasource:
    url: jdbc:mysql://YOUR_DB_HOST:3306/warehouse_wms?useSSL=true&...
    username: warehouse_user
    password: YourStrongPassword!

# 修改 JWT 密钥 (至少32字符)
jwt:
  secret: YourProductionSecretKeyAtLeast256BitsLong!
```

或使用环境变量 (推荐):

```bash
export DB_USERNAME=warehouse_user
export DB_PASSWORD=YourStrongPassword!
export JWT_SECRET=YourProductionSecretKeyAtLeast256BitsLong!
```

### 4. 编译部署后端

```bash
cd backend

# 编译打包
mvn clean package -DskipTests

# 运行
java -jar target/warehouse-wms-1.0.0.jar

# 或后台运行
nohup java -jar target/warehouse-wms-1.0.0.jar > /dev/null 2>&1 &
```

服务默认运行在 `http://localhost:8080/api`

### 5. 微信小程序配置

1. 在 [微信公众平台](https://mp.weixin.qq.com/) 注册小程序账号
2. 获取 AppID
3. 在小程序后台「开发管理 → 开发设置 → 服务器域名」添加你的后端域名
4. 打开微信开发者工具, 导入 `miniprogram/` 目录
5. 修改 `app.js` 中的 `BASE_URL` 为实际后端地址
6. 在 `static/` 目录放入 tabBar 图标文件 (81x81px PNG)
7. 预览测试后提交审核发布

### 6. 生产环境建议

- 使用 Nginx 反向代理后端, 配置 HTTPS
- MySQL 开启 binlog, 定期备份数据库
- 配置防火墙, 仅开放 80/443 端口
- JWT 密钥使用高强度随机字符串
- 建议部署在独立服务器/容器, 数据库与应用分离

---

## API 接口一览

| 模块 | 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|------|
| 认证 | POST | /auth/register | 公开 | 用户注册 |
| 认证 | POST | /auth/login | 公开 | 用户登录 |
| 认证 | POST | /auth/refresh | 公开 | 刷新Token |
| 认证 | GET  | /auth/info | 已登录 | 获取当前用户信息 |
| 认证 | PUT  | /auth/password | 已登录 | 修改密码 |
| 用户 | GET  | /user/list | ADMIN | 用户列表 |
| 用户 | PUT  | /user/{id}/role | ADMIN | 修改角色 |
| 用户 | PUT  | /user/{id}/status | ADMIN | 启用/禁用 |
| 商品 | GET  | /product/list | 已登录 | 商品列表(分页+搜索) |
| 商品 | POST | /product | ADMIN,KEEPER | 创建商品 |
| 商品 | PUT  | /product | ADMIN,KEEPER | 更新商品 |
| 商品 | DELETE | /product/{id} | ADMIN | 停用商品 |
| 入库 | GET  | /inbound/list | 已登录 | 入库单列表 |
| 入库 | POST | /inbound | ADMIN,KEEPER | 创建入库单 |
| 入库 | PUT  | /inbound/{id}/confirm | ADMIN,KEEPER | 确认入库(+库存) |
| 入库 | PUT  | /inbound/{id}/cancel | ADMIN,KEEPER | 取消入库单 |
| 出库 | GET  | /outbound/list | 已登录 | 出库单列表 |
| 出库 | POST | /outbound | ADMIN,KEEPER | 创建出库单 |
| 出库 | PUT  | /outbound/{id}/confirm | ADMIN,KEEPER | 确认出库(-库存) |
| 出库 | PUT  | /outbound/{id}/cancel | ADMIN,KEEPER | 取消出库单 |
| 盘点 | GET  | /inventory/list | 已登录 | 盘点单列表 |
| 盘点 | POST | /inventory | ADMIN,KEEPER | 创建盘点单 |
| 盘点 | PUT  | /inventory/{id}/confirm | ADMIN,KEEPER | 仅确认 |
| 盘点 | PUT  | /inventory/{id}/adjust | ADMIN | 确认+调整库存 |
| 调拨 | GET  | /transfer/list | 已登录 | 调拨单列表 |
| 调拨 | POST | /transfer | ADMIN,KEEPER | 创建调拨单 |
| 调拨 | PUT  | /transfer/{id}/confirm | ADMIN,KEEPER | 确认调拨 |
| 调拨 | PUT  | /transfer/{id}/cancel | ADMIN,KEEPER | 取消调拨 |
| 库存 | GET  | /stock/list | 已登录 | 库存列表 |
| 库存 | GET  | /stock/alert | 已登录 | 低库存预警 |
| 统计 | GET  | /dashboard/summary | 已登录 | 首页仪表盘数据 |
| 导出 | GET  | /data/export/products/excel | 已登录 | 导出商品Excel |
| 导出 | GET  | /data/export/products/csv | 已登录 | 导出商品CSV |
| 导出 | GET  | /data/export/inbound/excel | 已登录 | 导出入库Excel |
| 导出 | GET  | /data/export/stock/excel | 已登录 | 导出库存Excel |
| 导出 | GET  | /data/export/stock/pdf | 已登录 | 导出库存PDF |
| 导入 | POST | /data/import/products | ADMIN,KEEPER | 导入商品Excel |

---

## 默认账户

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | Admin@123 | 管理员 |

> 首次部署后请立即修改默认管理员密码！
