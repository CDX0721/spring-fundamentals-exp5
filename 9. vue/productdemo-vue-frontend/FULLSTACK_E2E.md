# 真实全栈 E2E 测试

这套测试不使用 `page.route(...)` 模拟 API。浏览器请求会经过：

```text
Chrome -> Vue -> Vite /api 代理 -> Spring Boot WebFlux -> R2DBC -> MySQL
```

原有的 `npm run test:e2e` 仍用于快速的前端回归测试，不会启动后端或数据库。

## 前置条件

- JDK 21
- Node.js 与前端依赖已安装
- Google Chrome
- MySQL 中存在商品 `1550`，也可以使用 `FULLSTACK_PRODUCT_ID` 指定其他已有商品
- 不使用 Maven Wrapper

## 运行方式

PowerShell：

```powershell
cd "C:\Users\Ming Qiu\IdeaProjects\spring-fundamentals\9. vue\productdemo-vue-frontend"

$env:FULLSTACK_DB_PASSWORD = "数据库密码"
$env:FULLSTACK_DB_HOST = "mysql"
$env:FULLSTACK_DB_PORT = "3306"
$env:FULLSTACK_DB_NAME = "oomall_demo"
$env:FULLSTACK_DB_USERNAME = "demouser"

npm run test:e2e:fullstack
```

数据库密码也可以使用已有的 `DB_PASSWORD`。密码不会写进项目文件。

如果 IDEA 中已经启动了后端，可以只让 Playwright 启动前端：

```powershell
$env:FULLSTACK_USE_EXISTING_BACKEND = "1"
npm run test:e2e:fullstack
```

## 自动启动后端时使用的 Maven

测试会依次查找：

1. `MAVEN_CMD` 环境变量
2. PATH 中的 `mvn.cmd`
3. IDEA 自带 Maven：
   `C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd`

也可以显式指定：

```powershell
$env:MAVEN_CMD = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
```

## 测试内容

- 使用数据库已有商品验证目录搜索和详情
- 验证真实 WebFlux SSE 流
- 验证 `Accept-Language` 经过浏览器和 Vite 代理到达后端
- 使用唯一临时商品验证创建、查询、修改和删除
- 验证 `X-User-Name` 写入创建者和修改者字段
- 测试结束后通过真实 API 清理临时商品

## 常用命令

```powershell
npm run test:e2e:fullstack
npm run test:e2e:fullstack:ui
npm run test:e2e:fullstack:headed
```

失败时查看：

```text
playwright-report-fullstack
test-results-fullstack
```
