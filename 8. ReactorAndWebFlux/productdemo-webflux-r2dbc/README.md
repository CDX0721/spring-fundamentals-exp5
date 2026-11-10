# Product Demo - Spring Boot 4.1.2 WebFlux + R2DBC

基于原始商品 Controller API 和 `product.sql` 三表结构实现的响应式商品后端。
项目使用 Java 21、Spring WebFlux、Spring Data R2DBC 和 `r2dbc-mysql`。

## 技术栈

- Java 21
- Spring Boot 4.1.2
- Spring WebFlux / Reactor Netty
- Spring Data R2DBC
- `io.asyncer:r2dbc-mysql`
- MySQL 8/9

数据库访问全链路非阻塞，不使用 JPA、JDBC、Druid 或 Servlet 容器。

## API

| Method | Path | Description |
| --- | --- | --- |
| GET | `/products/{id}` | 公开商品详情，组合活动价格和关联商品 |
| GET | `/products?name={name}` | 公开商品搜索 |
| GET | `/products/stream?name={name}` | SSE 流式返回商品，演示 `Flux` 和背压 |
| GET | `/functional/products/{id}` | 函数式 `RouterFunction` 端点 |
| POST | `/shops/{shopId}/products` | 创建商品 |
| GET | `/shops/{shopId}/products/{id}` | 管理端商品详情 |
| GET | `/shops/{shopId}/products?name={name}` | 管理端商品搜索 |
| PUT | `/shops/{shopId}/products/{id}` | 局部更新商品 |
| DELETE | `/shops/{shopId}/products/{id}` | 删除商品及依赖记录 |

普通接口使用统一响应：

```json
{
  "errno": 0,
  "errmsg": "Success",
  "data": {}
}
```

状态码：

- `200`：查询、更新、删除成功
- `201`：创建成功
- `400`：参数或字段错误
- `403`：超出店铺数据范围
- `404`：资源不存在
- `504`：响应式查询超时
- `500`：未预期错误

SSE 接口返回：

```text
event:product
id:1550
data:{"id":1550,"name":"...","price":...}
```

## Reactor / WebFlux 教学补充

代码中对应的知识点：

- `Mono`：单个商品、单次插入和空结果处理
- `Flux`：搜索和 SSE 流式响应
- `map`：实体到 VO 转换
- `flatMap`：依赖前一个结果的异步流程
- `concatMap`：按顺序 enrich 搜索结果
- `Mono.zip`：并行获取活动价格和关联商品
- `switchIfEmpty` / `defaultIfEmpty`：空结果和默认值
- `timeout`：响应式查询超时
- `limitRate`：SSE 输出的预取控制
- `doOnSubscribe` / `doOnNext` / `doFinally`：生命周期日志
- `@Transactional`：返回 `Mono`/`Flux` 的响应式事务
- `StepVerifier`：数据、错误和超时测试
- `WebTestClient`：普通接口、SSE 和函数式路由测试
- `RouterFunction` / `ServerResponse`：函数式 WebFlux 编程模型

## 数据库

应用使用：

- `goods_product`
- `goods_onsale`
- `goods_goods`

启动本地 MySQL：

```powershell
docker compose up -d mysql
```

或导入原始 SQL：

```powershell
mysql -uroot -p oomall_demo < "../4. SpringAOP/conf/mysql/sql/product.sql"
```

默认连接：

```text
r2dbc:mysql://localhost:3306/oomall_demo?serverZoneId=Asia/Shanghai
username: demouser
password: 123456
```

可通过 `DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`DB_PASSWORD` 和 `SERVER_PORT` 覆盖。

## 构建与运行

项目不再使用 Maven Wrapper。

推荐在 IntelliJ IDEA 中：

1. 打开 `pom.xml` 并导入为 Maven 项目。
2. 将 Project SDK 和 Maven Runner JRE 设置为 JDK 21。
3. 在 Maven 工具窗口执行 `test` 或运行 `ProductDemoApplication`。

如系统已安装 Maven，也可以直接执行：

```powershell
mvn test
mvn spring-boot:run
```

当前自动化测试不依赖真实数据库，共覆盖：

- 普通注解式 Controller
- 函数式 `RouterFunction`
- SSE 流式响应
- 参数校验和统一错误响应
- 活动价格与关联商品组合
- 资源不存在和店铺越权
- 响应式查询超时
- 创建、更新、删除和依赖记录清理
## 延伸阅读

- Spring Data R2DBC 开发指南：`docs/spring-data-r2dbc.md`
