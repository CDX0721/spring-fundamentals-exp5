import { expect, type APIRequestContext } from '@playwright/test'

export interface ApiEnvelope<T> {
  errno: number
  errmsg: string
  data?: T
}

export interface CustomerProduct {
  id: number
  shopId?: number
  name: string
  originalPrice?: number
  weight?: number
  price?: number
  barcode?: string
  unit?: string
  originPlace?: string
  quantity?: number
  maxQuantity?: number
  otherProduct?: CustomerProduct[]
}

export interface AdminProduct extends CustomerProduct {
  creator?: string
  modifier?: string
  gmtCreate?: string
  gmtModified?: string
}

export interface AdminApiOptions {
  locale?: string
  operator?: string
}

export function apiPath(path: string): string {
  return `/api${path}`
}

export async function getApi<T>(
  request: APIRequestContext,
  path: string,
  options: AdminApiOptions = {},
): Promise<ApiEnvelope<T>> {
  const response = await request.get(apiPath(path), {
    headers: apiHeaders(options),
  })
  expect(response.ok()).toBeTruthy()
  return response.json() as Promise<ApiEnvelope<T>>
}

export function apiHeaders(options: AdminApiOptions = {}): Record<string, string> {
  const headers: Record<string, string> = {
    Accept: 'application/json',
    'Accept-Language': options.locale ?? 'zh-CN',
  }
  if (options.operator) {
    headers['X-User-Name'] = options.operator
  }
  return headers
}
