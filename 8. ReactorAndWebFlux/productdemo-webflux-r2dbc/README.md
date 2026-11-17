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

### IDEA Run Configuration：普通运行环境变量

在 IDEA 中打开：

```text
Run
→ Edit Configurations
→ ProductDemoApplication
→ Environment variables
```

添加：

| 变量 | 示例值 |
| --- | --- |
| `DB_HOST` | `mysql` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `oomall_demo` |
| `DB_USERNAME` | `demouser` |
| `DB_PASSWORD` | 你的数据库密码 |
| `SERVER_PORT` | `8080` |

注意：

- 如果 MySQL 服务名 `mysql` 在 Windows 上不能解析，应改成 `localhost`。
- IDEA 运行在 Windows 上，而 MySQL 使用 Docker 映射到本机 `3306` 时，通常使用 `DB_HOST=localhost`、`DB_PORT=3306`。
- 测试配置使用 `application-test.yaml` 中的 `TEST_DB_*` 环境变量，和普通运行使用的 `DB_*` 不同。

### IDEA Console UTF-8 配置

在同一个 Run Configuration 中，把 VM options 设置为：

```text
-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
```

这样可以避免 IDEA Console 中的中文日志乱码。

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
