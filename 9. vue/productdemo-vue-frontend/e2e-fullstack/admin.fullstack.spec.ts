import { expect, test } from '@playwright/test'
import {
  apiHeaders,
  apiPath,
  getApi,
  type AdminProduct,
  type ApiEnvelope,
} from './support'

const SHOP_ID = Number(process.env.FULLSTACK_SHOP_ID ?? '10')
const OPERATOR = process.env.FULLSTACK_OPERATOR ?? 'e2e-admin'

let cleanupToken = ''

test.describe('真实全栈商品管理', () => {
  test.beforeEach(async ({ page }) => {
    await page.addInitScript(() => window.localStorage.clear())
  })

  test.afterEach(async ({ request }) => {
    if (!cleanupToken) return

    try {
      const result = await getApi<AdminProduct[]>(
        request,
        `/shops/${SHOP_ID}/products?name=${encodeURIComponent(cleanupToken)}`,
        { operator: OPERATOR },
      )
      for (const product of result.data ?? []) {
        await request.delete(apiPath(`/shops/${SHOP_ID}/products/${product.id}`), {
          headers: apiHeaders({ operator: OPERATOR }),
        })
      }
    } catch (error) {
      console.warn('清理全栈 E2E 临时商品失败：', error)
    } finally {
      cleanupToken = ''
    }
  })

  test('创建、读取、修改、删除穿过浏览器和真实数据库', async ({ page, request }, testInfo) => {
    cleanupToken = `e2e-product-${Date.now()}-${testInfo.workerIndex}`
    const updatedName = `${cleanupToken}-updated`

    await page.goto('/admin')
    await expect(page.getByTestId('admin-search')).toBeVisible()
    await page.getByTestId('admin-shop-id').fill(String(SHOP_ID))
    await page.getByTestId('admin-operator').fill(OPERATOR)
    await page.getByTestId('admin-create-product').click()

    await page.getByTestId('product-name').fill(cleanupToken)
    await page.getByTestId('product-original-price').fill('1234')
    await page.getByTestId('product-weight').fill('7')
    await page.getByTestId('product-barcode').fill(cleanupToken)
    await page.getByTestId('product-unit').fill('box')
    await page.getByTestId('product-origin-place').fill('Xiamen')

    const createResponsePromise = page.waitForResponse((response) => {
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'POST' &&
        pathname === `/api/shops/${SHOP_ID}/products`
      )
    })
    await page.getByTestId('product-save').click()
    const createResponse = await createResponsePromise
    expect(createResponse.status()).toBe(201)

    const createBody = (await createResponse.json()) as ApiEnvelope<AdminProduct>
    expect(createBody.errno).toBe(1)
    const productId = createBody.data?.id
    expect(productId).toEqual(expect.any(Number))
    if (!productId) {
      throw new Error('创建商品后没有返回商品 ID')
    }

    const actionMessage = page.getByTestId('admin-action-message')
    await expect(actionMessage).toContainText(`#${productId}`)

    const createdEnvelope = await getApi<AdminProduct>(
      request,
      `/shops/${SHOP_ID}/products/${productId}`,
      { operator: OPERATOR },
    )
    expect(createdEnvelope.data?.name).toBe(cleanupToken)
    expect(createdEnvelope.data?.creator).toBe(OPERATOR)

    const searchResponsePromise = page.waitForResponse((response) => {
      const url = decodeURIComponent(response.url())
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'GET' &&
        pathname === `/api/shops/${SHOP_ID}/products` &&
        url.includes(`name=${cleanupToken}`)
      )
    })
    await page.getByTestId('admin-search').fill(cleanupToken)
    expect((await searchResponsePromise).status()).toBe(200)

    let row = page.getByTestId('admin-product-row').filter({ hasText: cleanupToken }).first()
    await expect(row).toBeVisible({ timeout: 15_000 })

    const detailResponsePromise = page.waitForResponse((response) => {
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'GET' &&
        pathname === `/api/shops/${SHOP_ID}/products/${productId}`
      )
    })
    await row.getByTestId('admin-edit-product').click()
    expect((await detailResponsePromise).status()).toBe(200)
    await expect(page.getByTestId('product-name')).toHaveValue(cleanupToken)

    await page.getByTestId('product-name').fill(updatedName)
    await page.getByTestId('product-original-price').fill('4321')

    const updateResponsePromise = page.waitForResponse((response) => {
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'PUT' &&
        pathname === `/api/shops/${SHOP_ID}/products/${productId}`
      )
    })
    await page.getByTestId('product-save').click()
    expect((await updateResponsePromise).status()).toBe(200)
    await expect(actionMessage).toContainText(`#${productId}`)

    const updatedEnvelope = await getApi<AdminProduct>(
      request,
      `/shops/${SHOP_ID}/products/${productId}`,
      { operator: OPERATOR },
    )
    expect(updatedEnvelope.data?.name).toBe(updatedName)
    expect(updatedEnvelope.data?.originalPrice).toBe(4321)
    expect(updatedEnvelope.data?.modifier).toBe(OPERATOR)

    const updatedSearchResponsePromise = page.waitForResponse((response) => {
      const url = decodeURIComponent(response.url())
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'GET' &&
        pathname === `/api/shops/${SHOP_ID}/products` &&
        url.includes(`name=${updatedName}`)
      )
    })
    await page.getByTestId('admin-search').fill(updatedName)
    expect((await updatedSearchResponsePromise).status()).toBe(200)

    row = page.getByTestId('admin-product-row').filter({ hasText: updatedName }).first()
    await expect(row).toBeVisible({ timeout: 15_000 })

    page.once('dialog', (dialog) => dialog.accept())
    const deleteResponsePromise = page.waitForResponse((response) => {
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'DELETE' &&
        pathname === `/api/shops/${SHOP_ID}/products/${productId}`
      )
    })
    await row.getByTestId('admin-delete-product').click()
    expect((await deleteResponsePromise).status()).toBe(200)
    await expect(actionMessage).toContainText(`#${productId}`)
    await expect(page.getByTestId('admin-product-row').filter({ hasText: updatedName })).toHaveCount(0)

    const missingResponse = await request.get(
      apiPath(`/shops/${SHOP_ID}/products/${productId}`),
      { headers: apiHeaders({ operator: OPERATOR }) },
    )
    expect(missingResponse.status()).toBe(404)
    const missingBody = (await missingResponse.json()) as ApiEnvelope<AdminProduct>
    expect(missingBody.errno).toBe(4)
  })
})
