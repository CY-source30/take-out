# sky-take-out

苍穹外卖后端服务项目，基于 Spring Boot + MyBatis 构建，提供管理端和用户端接口，覆盖员工管理、菜品管理、套餐管理、购物车、地址簿、订单、报表、WebSocket 催单/来单提醒等业务。

## 技术栈

- Java 17
- Spring Boot 2.7.3
- Spring MVC
- MyBatis
- MySQL
- Redis
- PageHelper
- Druid
- Lombok
- JWT
- Knife4j / Swagger
- WebSocket
- Spring Cache
- Spring Scheduling
- 阿里云 OSS
- 微信登录 / 微信支付相关工具类

## 项目结构

```text
sky-take-out
├── sky-common      公共模块：常量、异常、返回结果、上下文、JWT、OSS、微信支付等工具
├── sky-pojo        数据对象模块：DTO、Entity、VO
└── sky-server      服务模块：Controller、Service、Mapper、配置、拦截器、AOP、定时任务
```

### sky-common

主要包含：

- `constant`：业务常量
- `context`：ThreadLocal 当前用户上下文
- `enumeration`：枚举定义
- `exception`：业务异常
- `json`：Jackson 对象映射器
- `properties`：配置属性类
- `result`：统一响应结果
- `utils`：JWT、HTTP、OSS、微信支付工具

### sky-pojo

主要包含：

- `dto`：请求参数对象
- `entity`：数据库实体对象
- `vo`：接口响应视图对象

### sky-server

主要包含：

- `controller.admin`：管理端接口
- `controller.user`：用户端接口
- `service` / `service.impl`：业务逻辑
- `mapper`：MyBatis Mapper 接口
- `resources/mapper`：MyBatis XML SQL
- `interceptor`：JWT 登录校验
- `aspect`：公共字段自动填充 AOP
- `task`：订单定时任务
- `webSocket`：WebSocket 消息推送

## 环境要求

- JDK 17
- Maven 3.6+
- MySQL 8.x
- Redis

## 本地配置

默认启用 `dev` 环境：

```yaml
spring:
  profiles:
    active: dev
```

开发环境配置文件：

```text
sky-server/src/main/resources/application-dev.yml
```

默认配置包括：

- MySQL：`localhost:3306/sky_take_out`
- Redis：`localhost:6379`
- 服务端口：`8080`

启动前请确认本地已创建数据库 `sky_take_out`，并根据实际环境修改数据库、Redis、JWT、OSS、微信相关配置。

> 注意：当前 `application-dev.yml` 中包含开发环境密码和密钥信息，生产环境不要直接使用，应改为环境变量、配置中心或私密配置文件管理。

## 启动方式

在项目根目录执行：

```bash
mvn clean package
```

启动服务模块：

```bash
mvn -pl sky-server spring-boot:run
```

也可以直接运行入口类：

```text
sky-server/src/main/java/com/sky/SkyApplication.java
```

服务启动后默认访问地址：

```text
http://localhost:8080
```

接口文档地址：

```text
http://localhost:8080/doc.html
```

## 主要接口模块

### 管理端

基础路径以 `/admin` 开头。

- `/admin/employee`：员工登录、分页查询、新增、修改、启停、修改密码
- `/admin/category`：分类分页、新增、修改、启停、删除、列表查询
- `/admin/dish`：菜品分页、详情、新增、修改、启停、删除、按分类查询
- `/admin/setmeal`：套餐分页、新增、详情、修改、删除、启停
- `/admin/order`：订单搜索、详情、统计、取消、接单、拒单、派送、完成
- `/admin/shop`：店铺营业状态
- `/admin/common/upload`：文件上传
- `/admin/report`：用户统计、营业额统计

### 用户端

基础路径以 `/user` 开头。

- `/user/user/login`：微信用户登录
- `/user/shop/status`：查询店铺营业状态
- `/user/category/list`：分类列表
- `/user/dish/list`：菜品列表
- `/user/setmeal/list`：套餐列表
- `/user/setmeal/dish/{id}`：套餐菜品详情
- `/user/addressBook`：地址簿新增、修改、删除、查询、默认地址
- `/user/shoppingCart`：购物车添加、减少、列表、清空
- `/user/order`：下单、支付、历史订单、订单详情、再来一单、取消、催单

## 认证说明

项目使用 JWT 进行登录认证。

管理端：

- 登录接口：`POST /admin/employee/login`
- Token 请求头名称：`token`

用户端：

- 登录接口：`POST /user/user/login`
- Token 请求头名称：`authentication`

当前登录用户 ID 会在拦截器中解析后写入 `BaseContext`，供 Service、AOP 自动填充等逻辑使用。

## 公共字段自动填充

项目通过自定义注解 `@AutoFill` 和 AOP 自动填充实体公共字段。

支持的操作类型：

- `OperationType.INSERT`
- `OperationType.UPDATE`

常见自动填充字段：

- `createTime`
- `createUser`
- `updateTime`
- `updateUser`

## 定时任务

订单定时任务位于：

```text
sky-server/src/main/java/com/sky/task/OrderTask.java
```

包含：

- 每分钟检查并取消超时未支付订单
- 每天凌晨处理派送中且超时的订单为已完成

## WebSocket

WebSocket 服务路径：

```text
/ws/{sid}
```

主要用于：

- 新订单提醒
- 用户催单提醒

## 开发注意事项

当前项目适合学习和本地开发，但投入生产前建议重点处理以下事项：

- 将明文数据库密码、Redis 密码、JWT secret、微信 secret 等敏感信息迁移到安全配置中
- 完善订单状态流转校验，避免非法状态直接更新
- 修复下单时购物车判空逻辑
- 完善微信登录失败时的异常处理
- 将支付流程从模拟支付调整为真实异步回调确认
- 报表 SQL 应按传入日期范围过滤，并按业务状态统计有效订单
- WebSocket 会话 Map 建议改为线程安全集合
- 增加单元测试和接口集成测试

## 常用命令

编译：

```bash
mvn clean compile
```

打包：

```bash
mvn clean package
```

启动服务：

```bash
mvn -pl sky-server spring-boot:run
```

运行测试：

```bash
mvn test
```

