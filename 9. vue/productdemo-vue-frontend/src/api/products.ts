import axios from 'axios'
import { apiUrl, request } from '@/api/client'
import type {
  AdminProduct,
  CustomerProduct,
  LocaleCode,
  ProductPayload,
} from '@/types/api'

export function searchProducts(
  name: string,
  locale: LocaleCode,
  signal?: AbortSignal,
): Promise<CustomerProduct[]> {
  return request<CustomerProduct[]>(
    `/products?name=${encodeURIComponent(name)}`,
    { locale, signal },
  )
}

export function getProduct(id: number, locale: LocaleCode): Promise<CustomerProduct> {
  return request<CustomerProduct>(`/products/${id}`, { locale })
}

export function searchAdminProducts(
  shopId: number,
  name: string,
  locale: LocaleCode,
  signal?: AbortSignal,
): Promise<AdminProduct[]> {
  return request<AdminProduct[]>(
    `/shops/${shopId}/products?name=${encodeURIComponent(name)}`,
    { locale, signal },
  )
}

export function getAdminProduct(
  shopId: number,
  id: number,
  locale: LocaleCode,
): Promise<AdminProduct> {
  return request<AdminProduct>(`/shops/${shopId}/products/${id}`, { locale })
}

export function createProduct(
  shopId: number,
  payload: ProductPayload,
  locale: LocaleCode,
  operator: string,
): Promise<AdminProduct> {
  return request<AdminProduct>(`/shops/${shopId}/products`, {
    method: 'POST',
    body: payload,
    locale,
    operator,
  })
}

export function updateProduct(
  shopId: number,
  id: number,
  payload: ProductPayload,
  locale: LocaleCode,
  operator: string,
): Promise<void> {
  return request<void>(`/shops/${shopId}/products/${id}`, {
    method: 'PUT',
    body: payload,
    locale,
    operator,
  })
}

export function deleteProduct(
  shopId: number,
  id: number,
  locale: LocaleCode,
  operator: string,
): Promise<void> {
  return request<void>(`/shops/${shopId}/products/${id}`, {
    method: 'DELETE',
    locale,
    operator,
  })
}

/**
 * 读取后端 SSE 商品流。WebFlux 返回 event:product / data:{...}。
 */
export async function streamProducts(
  name: string,
  locale: LocaleCode,
  onProduct: (product: CustomerProduct) => void,
  signal: AbortSignal,
): Promise<void> {
  const response = await axios.get<ReadableStream<Uint8Array>>(
    apiUrl(`/products/stream?name=${encodeURIComponent(name)}`),
    {
      adapter: 'fetch',
      responseType: 'stream',
      headers: {
        Accept: 'text/event-stream',
        'Accept-Language': locale,
      },
      signal,
    },
  )

  if (!response.data) {
    throw new Error('流式响应没有可读取的数据流。')
  }

  const reader = response.data.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })

    const blocks = buffer.split('\n\n')
    buffer = blocks.pop() ?? ''

    for (const block of blocks) {
      const data = block
        .split('\n')
        .filter((line) => line.startsWith('data:'))
        .map((line) => line.slice(5).trim())
        .join('\n')

      if (!data) continue
      try {
        onProduct(JSON.parse(data) as CustomerProduct)
      } catch {
        // 忽略不完整或非商品事件
      }
    }
  }
}