# 货架 Product Atlas

Vue 3 + TypeScript + Tailwind CSS 商品前端，对应 Spring WebFlux + R2DBC 后端。

## 功能

- 公开商品目录：模糊搜索、详情、活动价格、库存、关联商品
- SSE 实时商品流
- 管理台：按店铺搜索、创建、编辑、删除商品
- 请求头支持 `Accept-Language`（中文 / English）
- 管理端通过 `X-User-Name` 传递操作者
- 响应式布局与键盘可访问焦点样式

## API 配置

开发环境默认通过 Vite proxy 访问：

```text
frontend /api -> http://localhost:8080
```

复制环境变量文件：

```powershell
Copy-Item .env.example .env.local
```

配置：

```env
VITE_API_BASE_URL=/api
VITE_API_PROXY_TARGET=http://localhost:8080
```

生产环境可以直接设置后端地址：

```env
VITE_API_BASE_URL=http://localhost:8080
```

生产环境跨域访问时，需要在后端配置 CORS。

## 启动

```powershell
npm install
npm run dev
```

访问：

```text
http://localhost:5173
```

## 构建

```powershell
npm run build
npm run preview
```

## 对应接口

- `GET /products/{id}`
- `GET /products?name=`
- `GET /products/stream?name=`
- `POST /shops/{shopId}/products`
- `GET /shops/{shopId}/products`
- `GET /shops/{shopId}/products/{id}`
- `PUT /shops/{shopId}/products/{id}`
- `DELETE /shops/{shopId}/products/{id}`

管理端默认店铺 ID 为 `10`，操作者默认为 `admin2`，可在页面顶部修改。

## 后端已经在 IDEA 中启动时

如果 Spring Boot 已经运行在 `http://127.0.0.1:8080`，可以让 Playwright 只启动前端：

```powershell
$env:FULLSTACK_USE_EXISTING_BACKEND = "1"

npm run test:e2e:fullstack
```

这样 Playwright 不会再次启动后端，只负责启动前端并执行真实全栈 E2E 测试。

## 查看 Playwright 测试报告

模拟 API 测试报告：

```powershell
npx playwright show-report
```

真实全栈测试报告：

```powershell
npx playwright show-report playwright-report-fullstack
```

报告目录：

```text
playwright-report
playwright-report-fullstack
```

失败截图和 trace 目录：

```text
test-results
test-results-fullstack
```
