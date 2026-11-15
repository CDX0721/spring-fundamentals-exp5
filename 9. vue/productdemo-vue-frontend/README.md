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