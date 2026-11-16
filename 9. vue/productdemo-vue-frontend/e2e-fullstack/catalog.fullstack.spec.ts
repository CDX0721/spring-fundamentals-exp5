import { expect, test } from '@playwright/test'
import {
  getApi,
  type ApiEnvelope,
  type CustomerProduct,
} from './support'

const PRODUCT_ID = Number(process.env.FULLSTACK_PRODUCT_ID ?? '1550')

test.describe('真实全栈商品目录', () => {
  test.beforeEach(async ({ page }) => {
    await page.addInitScript(() => window.localStorage.clear())
  })

  test('浏览器、Vue、WebFlux、R2DBC 和 MySQL 完成搜索与详情', async ({ page, request }) => {
    const detailEnvelope = await getApi<CustomerProduct>(request, `/products/${PRODUCT_ID}`)
    expect(detailEnvelope.errno).toBe(0)

    const product = detailEnvelope.data
    expect(product?.id).toBe(PRODUCT_ID)
    if (!product) {
      throw new Error(`数据库中不存在商品 ${PRODUCT_ID}`)
    }

    await page.goto('/')
    await expect(page.getByTestId('catalog-search')).toBeVisible()

    const searchResponsePromise = page.waitForResponse((response) => {
      const url = decodeURIComponent(response.url())
      return (
        response.request().method() === 'GET' &&
        url.includes(`/api/products?name=${product.name}`)
      )
    })
    await page.getByTestId('catalog-search').fill(product.name)
    const searchResponse = await searchResponsePromise
    expect(searchResponse.status()).toBe(200)

    const searchBody = (await searchResponse.json()) as ApiEnvelope<CustomerProduct[]>
    expect(searchBody.errno).toBe(0)
    expect(searchBody.data?.some((item) => item.id === PRODUCT_ID)).toBe(true)

    const card = page.getByTestId('product-card').filter({ hasText: product.name }).first()
    await expect(card).toBeVisible({ timeout: 15_000 })

    const detailResponsePromise = page.waitForResponse((response) => {
      const pathname = new URL(response.url()).pathname
      return (
        response.request().method() === 'GET' &&
        pathname === `/api/products/${PRODUCT_ID}`
      )
    })
    await card.click()
    expect((await detailResponsePromise).status()).toBe(200)

    const detail = page.getByTestId('product-detail')
    await expect(detail).toBeVisible()
    await expect(detail).toContainText(product.name)
    await expect(detail).toContainText(`#${PRODUCT_ID}`)
  })

  test('SSE 事件由真实 WebFlux 后端流式返回并渲染', async ({ page, request }) => {
    const detailEnvelope = await getApi<CustomerProduct>(request, `/products/${PRODUCT_ID}`)
    const product = detailEnvelope.data
    if (!product) {
      throw new Error(`数据库中不存在商品 ${PRODUCT_ID}`)
    }

    await page.goto('/')
    await page.getByTestId('catalog-search').fill(product.name)

    const streamResponsePromise = page.waitForResponse((response) => {
      const url = decodeURIComponent(response.url())
      return (
        response.request().method() === 'GET' &&
        url.includes(`/api/products/stream?name=${product.name}`) &&
        response.status() === 200
      )
    })
    await page.getByTestId('stream-toggle').click()
    expect((await streamResponsePromise).status()).toBe(200)

    const streamResults = page.getByTestId('stream-results')
    await expect(streamResults).toBeVisible({ timeout: 15_000 })
    await expect(streamResults).toContainText(`#${PRODUCT_ID}`)
  })

  test('Locale 请求头穿过 Vite 代理并到达真实后端', async ({ page }) => {
    await page.goto('/')
    await page.getByTestId('locale-en-US').click()

    const name = `e2e-missing-${Date.now()}`
    const requestPromise = page.waitForRequest((request) => {
      const url = decodeURIComponent(request.url())
      return request.method() === 'GET' && url.includes(`/api/products?name=${name}`)
    })
    await page.getByTestId('catalog-search').fill(name)

    const browserRequest = await requestPromise
    expect((await browserRequest.allHeaders())['accept-language']).toBe('en-US')

    const response = await browserRequest.response()
    expect(response?.status()).toBe(200)
    const body = (await response?.json()) as ApiEnvelope<CustomerProduct[]>
    expect(body.errno).toBe(0)
    expect(body.data).toEqual([])
  })
})
