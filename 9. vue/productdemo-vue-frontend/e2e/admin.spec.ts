import { expect, test, type Page, type Route } from '@playwright/test'

const product = {
  id: 1001,
  shopId: 10,
  name: '测试苹果',
  originalPrice: 1000,
  weight: 10,
  barcode: '123456',
  unit: '盒',
  originPlace: '厦门',
  creator: 'admin2',
  gmtCreate: '2026-11-16T10:00:00',
}

async function fulfillJson(route: Route, data: unknown, errno = 0) {
  await route.fulfill({
    status: errno === 1 ? 201 : 200,
    contentType: 'application/json; charset=utf-8',
    body: JSON.stringify({ errno, errmsg: errno === 1 ? 'Created Successfully' : 'Success', data }),
  })
}

async function setupAdminRoutes(page: Page) {
  await page.route(/\/api\/shops\/10\/products\?name=.*/, (route) => fulfillJson(route, [product]))
  await page.route(/\/api\/shops\/10\/products\/1001$/, async (route) => {
    const method = route.request().method()
    if (method === 'GET') {
      await fulfillJson(route, product)
      return
    }
    await fulfillJson(route, undefined)
  })
  await page.route(/\/api\/shops\/10\/products$/, async (route) => {
    if (route.request().method() === 'POST') {
      await fulfillJson(route, { ...product, id: 1002, name: '新上架商品' }, 1)
      return
    }
    await route.fallback()
  })
}

test('管理台展示商品并加载编辑表单', async ({ page }) => {
  await setupAdminRoutes(page)
  await page.goto('/admin')

  await expect(page.getByTestId('admin-product-row')).toHaveCount(1)
  await page.getByTestId('admin-edit-product').click()

  await expect(page.getByTestId('product-name')).toHaveValue('测试苹果')
  await expect(page.getByTestId('product-original-price')).toHaveValue('1000')
  await expect(page.getByText('编辑 #1001')).toBeVisible()
})

test('创建商品并显示成功反馈', async ({ page }) => {
  await setupAdminRoutes(page)
  let postedBody: Record<string, unknown> | null = null
  await page.route(/\/api\/shops\/10\/products$/, async (route) => {
    if (route.request().method() === 'POST') {
      postedBody = route.request().postDataJSON() as Record<string, unknown>
      await fulfillJson(route, { ...product, id: 1002, name: String(postedBody.name) }, 1)
      return
    }
    await route.fallback()
  })

  await page.goto('/admin')
  await page.getByTestId('admin-create-product').click()
  await page.getByTestId('product-name').fill('新上架商品')
  await page.getByTestId('product-original-price').fill('1200')
  await page.getByTestId('product-weight').fill('6')
  await page.getByTestId('product-unit').fill('瓶')
  await page.getByTestId('product-origin-place').fill('福州')
  await page.getByTestId('product-save').click()

  await expect(page.getByText('商品 #1002 已创建。')).toBeVisible()
  expect(postedBody?.name).toBe('新上架商品')
  expect(postedBody?.originalPrice).toBe(1200)
})

test('修改商品并提交 PUT 请求', async ({ page }) => {
  await setupAdminRoutes(page)
  let putBody: Record<string, unknown> | null = null
  await page.route(/\/api\/shops\/10\/products\/1001$/, async (route) => {
    if (route.request().method() === 'PUT') {
      putBody = route.request().postDataJSON() as Record<string, unknown>
      await fulfillJson(route, undefined)
      return
    }
    if (route.request().method() === 'GET') {
      await fulfillJson(route, product)
      return
    }
    await route.fallback()
  })

  await page.goto('/admin')
  await page.getByTestId('admin-edit-product').click()
  await page.getByTestId('product-name').fill('改名后的苹果')
  await page.getByTestId('product-save').click()

  await expect(page.getByText('商品 #1001 已更新。')).toBeVisible()
  expect(putBody?.name).toBe('改名后的苹果')
})

test('删除商品并发送 DELETE 请求', async ({ page }) => {
  await setupAdminRoutes(page)
  let deleted = false
  await page.route(/\/api\/shops\/10\/products\/1001$/, async (route) => {
    if (route.request().method() === 'DELETE') {
      deleted = true
      await fulfillJson(route, undefined)
      return
    }
    if (route.request().method() === 'GET') {
      await fulfillJson(route, product)
      return
    }
    await route.fallback()
  })
  page.on('dialog', (dialog) => dialog.accept())

  await page.goto('/admin')
  await page.getByTestId('admin-delete-product').click()

  await expect(page.getByText('商品 #1001 已删除。')).toBeVisible()
  expect(deleted).toBe(true)
})