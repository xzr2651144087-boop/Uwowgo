# Uwowgo 电商平台系统管理

## 项目简介

Uwowgo 是一个基于 MySQL、Spring Boot、Vue 3 的前后端分离电商平台系统管理项目，围绕现有 `mall_system.sql` 的 20 张表实现了完整的课程展示型业务闭环：

- 用户登录、用户管理、地址管理
- 分类、品牌、商品、SKU 管理
- 商品浏览、加入购物车、提交订单、模拟支付
- 订单查询、取消订单、库存日志、订单状态日志
- 收藏、评价、优惠券、售后、操作日志等扩展模块
- 后台统计面板与多模块管理页面

项目已经将原始建表脚本复制到 `database/01_schema.sql`，并补充了索引、视图和演示数据。

## 技术栈

### 后端

- Java 17
- Spring Boot 3.4.6
- Spring Web
- Spring Data JPA
- MySQL Driver
- Lombok
- Jakarta Validation
- Maven Wrapper

### 前端

- Vue 3
- TypeScript
- Vite
- Vue Router
- Pinia
- Axios
- Element Plus
- ECharts（已加入依赖，当前页面以统计卡片和趋势表为主）

## 目录结构

```text
Uwowgo
├── database
│   ├── 01_schema.sql
│   ├── 02_indexes.sql
│   ├── 03_views.sql
│   └── 04_seed_data.sql
├── backend
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── src/main/...
├── frontend
│   ├── package.json
│   ├── vite.config.ts
│   └── src/...
├── mall_system.sql
└── README.md
```

## 数据库初始化

请按以下顺序执行 SQL：

1. `database/01_schema.sql`
2. `database/02_indexes.sql`
3. `database/03_views.sql`
4. `database/04_seed_data.sql`

说明：

- `01_schema.sql` 保留了原始建表内容，已从根目录 `mall_system.sql` 复制而来。
- `02_indexes.sql` 只补充了原脚本缺少的复合索引，没有重复创建已有同名索引。
- `03_views.sql` 包含：
  - `v_product_display`
  - `v_cart_detail`
  - `v_order_summary`
- `04_seed_data.sql` 已写入管理员、普通用户、分类、品牌、商品、SKU、地址、购物车、订单、评价、优惠券、售后与日志演示数据。

默认数据库名为：

```sql
mall_system
```

## 后端启动

后端配置文件：

- `backend/src/main/resources/application.yml`

默认数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mall_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
    username: root
    password: 123456
```

如果你的 MySQL 用户名或密码不同，请先修改这里。

启动步骤：

```bash
cd backend
mvnw.cmd spring-boot:run
```

如果在类 Unix 环境：

```bash
cd backend
./mvnw spring-boot:run
```

本地已完成一次后端编译校验：

```bash
mvnw.cmd -DskipTests compile
```

## 前端启动

启动步骤：

```bash
cd frontend
npm install
npm run dev
```

默认访问地址：

```text
http://localhost:5173
```

说明：

- Axios 默认请求后端 `http://localhost:8080`
- 请求会自动从本地登录信息中附带 `X-User-Id` 和 `X-User-Role`，用于后台操作日志和订单状态操作

## 默认账号

### 管理员

- 用户名：`admin`
- 密码：`123456`

### 普通用户

- 用户名：`user1`
- 密码：`123456`

- 用户名：`user2`
- 密码：`123456`

## 已实现功能

### 核心闭环

- 用户登录
- 商品分页浏览、分类筛选、品牌筛选、名称搜索
- 商品详情与 SKU 选择
- 加入购物车
- 购物车数量修改、勾选、删除
- 从购物车创建订单
- 模拟支付
- 订单详情查看
- 待支付订单取消
- 下单扣减库存、取消回滚库存、后台手动调库存记录库存日志

### 后台管理

- 用户管理
- 分类管理（一级/二级）
- 品牌管理
- 商品管理
- SKU 管理
- 订单管理
- 优惠券管理
- 后台首页统计

### 扩展模块

- 地址管理
- 商品收藏
- 商品评价
- 用户优惠券
- 售后申请与后台处理
- 操作日志
- 订单状态日志

## 核心业务说明

### 下单流程

核心事务方法位于：

- `backend/src/main/java/com/example/uwowgo/service/impl/OrderServiceImpl.java`

`createOrderFromCart` 已使用 `@Transactional`，并在 Service 层完成以下步骤：

1. 查询用户已选中的购物车项
2. 校验购物车是否为空
3. 校验商品上架状态、SKU 启用状态和库存
4. 计算商品总额、优惠、运费和实付金额
5. 创建订单主表并生成唯一订单号
6. 生成订单明细快照
7. 扣减 SKU 库存
8. 写入 `inventory_logs`
9. 写入 `order_status_logs`
10. 清理已下单购物车项
11. 返回完整订单详情

### 支付流程

核心逻辑位于：

- `backend/src/main/java/com/example/uwowgo/service/impl/PaymentServiceImpl.java`

已实现：

- 模拟支付
- 写入 `payments`
- 更新 `orders.payment_status` 和 `orders.order_status`
- 写入 `order_status_logs`
- 更新商品销量
- 写入 `operation_logs`

## 推荐演示路径

### 用户端

1. 使用 `user1 / 123456` 登录
2. 进入商品列表页筛选商品
3. 查看商品详情并加入购物车
4. 进入购物车，选择地址和优惠券
5. 提交订单
6. 在订单列表或订单详情中点击“模拟支付”
7. 查看订单状态变化和订单详情

### 管理端

1. 使用 `admin / 123456` 登录
2. 进入后台首页查看统计卡片和最近订单
3. 打开商品管理，新增或修改商品
4. 打开 SKU 管理，调整库存和状态
5. 打开用户管理查看普通用户
6. 打开订单管理，对已支付订单执行发货或完成
7. 打开分类、品牌、优惠券页完成基础 CRUD 演示

## 截图建议

实验报告可以优先截以下页面：

1. 登录页
2. 商品卡片列表页
3. 商品详情页
4. 购物车页
5. 订单详情页
6. 后台首页统计页
7. 后台商品管理页
8. 后台订单管理页

## 当前校验情况

- 已完成数据库脚本整理
- 已完成后端编译通过
- 前端代码已完整生成
- 当前环境下 `npm install` 出现长时间网络阻塞，前端依赖安装与构建未在本机完成最终验证

如果网络恢复，进入 `frontend` 后执行：

```bash
npm install
npm run build
```

即可继续完成前端构建校验。
