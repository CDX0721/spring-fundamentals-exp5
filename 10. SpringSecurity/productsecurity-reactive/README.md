# productsecurity-reactive

基于 Spring Boot 4.2、WebFlux、Spring Data R2DBC、Spring Security 和 JWT 的响应式商品后端。

## 功能

- 公开商品查询：`GET /products/{id}`、`GET /products?name=...`
- JWT 登录：`POST /auth/login`，密码校验由 `ReactiveAuthenticationManager`（`ReactiveUserDetailsService` + `PasswordEncoder`）完成
- 管理端商品 CRUD：`/shops/{shopId}/products`
- 管理端方法级权限：`@PreAuthorize("hasPermission(#shopId, '短码')")`
- JWT 登录用户自动拥有 `PC/PR/PS/PU/PD` 全部权限
- token 的 `departId` 非 0 时必须等于目标 `shopId`
- `departId=0` 为平台账号，可跨商铺操作
- R2DBC 只读查询和写操作事务
- 响应式统一异常响应：`errno`、`errmsg`
- AES-GCM 用户敏感字段加密和 HMAC 防篡改

## 权限短码

| 短码 | 含义 |
|---|---|
| `PC` | 创建商品 |
| `PR` | 查询商品 |
| `PS` | 搜索商品 |
| `PU` | 修改商品 |
| `PD` | 删除商品 |

## 环境变量

```powershell
$env:DB_HOST = "mysql"
$env:DB_PORT = "3306"
$env:DB_NAME = "oomall_demo"
$env:DB_USERNAME = "demouser"
$env:DB_PASSWORD = "数据库密码"
$env:JWT_DEPART_ID = "0"
```

可选配置：

```powershell
$env:JWT_SECRET = "至少32字节的签名密钥"
$env:USER_DATA_AES_KEY = "Base64编码的32字节AES密钥"
$env:USER_DATA_HMAC_KEY = "Base64编码的HMAC密钥"
$env:SERVER_PORT = "8081"
```

## 测试

```powershell
mvn test
```

测试使用真实 MySQL、真实 JWT 编码器和真实 R2DBC Repository，不使用 Mock。

测试账号：

```text
SG000001 / 123456
```

## 运行

```powershell
mvn spring-boot:run
```

默认端口为 `8081`。

## Docker

先打包：

```powershell
mvn package
```

再构建镜像：

```powershell
docker build -t productsecurity-reactive:0.0.1-SNAPSHOT .
```
