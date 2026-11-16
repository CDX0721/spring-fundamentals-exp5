import { expect, test, type Page, type Route } from '@playwright/test'

const product = {
  id: 1001,
  shopId: 10,
  name: '测试苹果',
  originalPrice: 1000,
  weight: 10,
  price: 880,
  barcode: '123456',
  unit: '盒',
  originPlace: '厦门',
  quantity: 20,
  maxQuantity: 50,
  otherProduct: [
    {
      id: 1002,
      shopId: 10,
      name: '测试雪梨',
      originalPrice: 500,
      weight: 8,
      price: 450,
      unit: '盒',
      originPlace: '漳州',
      otherProduct: [],
    },
  ],
}

async function fulfillJson(route: Route, data: unknown, errno = 0) {
  await route.fulfill({
    status: 200,
    contentType: 'application/json; charset=utf-8',
    body: JSON.stringify({ errno, errmsg: 'Success', data }),
  })
}

async function mockCatalog(page: Page) {
  await page.route(/\/api\/products\?name=.*/, (route) => fulfillJson(route, [product]))
  await page.route(/\/api\/products\/1001$/, (route) => fulfillJson(route, product))
}

test('商品目录加载、搜索并打开详情', async ({ page }) => {
  await mockCatalog(page)

  await page.goto('/')
  await expect(page.getByTestId('product-card')).toBeVisible()
  await expect(page.getByText('测试苹果')).toBeVisible()
  await expect(page.getByText('¥8.80')).toBeVisible()

  await page.getByTestId('catalog-search').fill('苹果')
  await expect(page.getByTestId('product-card')).toHaveCount(1)

  await page.getByTestId('product-card').click()
  await expect(page.getByTestId('product-detail')).toBeVisible()
  await expect(page.getByText('PRODUCT DETAIL')).toBeVisible()
  await expect(page.getByText('测试雪梨')).toBeVisible()
})

test('切换 English 后搜索请求携带 en-US', async ({ page }) => {
  const requests: string[] = []
  await page.route(/\/api\/products\?name=.*/, async (route) => {
    requests.push(route.request().headers()['accept-language'] ?? '')
    await fulfillJson(route, [])
  })

  await page.goto('/')
  await page.getByTestId('locale-en-US').click()
  await page.getByTestId('catalog-search').fill('apple')

  await expect.poll(() => requests.at(-1)).toBe('en-US')
})

test('SSE 实时流把事件追加到预览区', async ({ page }) => {
  await page.route(/\/api\/products\?name=.*/, (route) => fulfillJson(route, []))
  await page.route(/\/api\/products\/stream\?name=.*/, async (route) => {
    const event = JSON.stringify({
      id: 2001,
      name: '流式苹果',
      price: 990,
      unit: '盒',
      quantity: 3,
      otherProduct: [],
    })
    await route.fulfill({
      status: 200,
      headers: { 'content-type': 'text/event-stream; charset=utf-8' },
      body: `event:product\ndata:${event}\n\n`,
    })
  })

  await page.goto('/')
  await page.getByTestId('stream-toggle').click()

  await expect(page.getByText('实时流预览')).toBeVisible()
  await expect(page.getByText('流式苹果')).toBeVisible()
})