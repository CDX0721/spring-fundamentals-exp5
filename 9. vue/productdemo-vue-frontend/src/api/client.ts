import axios, { AxiosError } from 'axios'
import type { ApiResponse, LocaleCode } from '@/types/api'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '')

const http = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
})

export class ApiError extends Error {
  readonly errno: number
  readonly status: number

  constructor(message: string, errno = -1, status = 0) {
    super(message)
    this.name = 'ApiError'
    this.errno = errno
    this.status = status
  }
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
  locale: LocaleCode
  operator?: string
  signal?: AbortSignal
}

export async function request<T>(path: string, options: RequestOptions): Promise<T> {
  const headers: Record<string, string> = {
    Accept: 'application/json',
    'Accept-Language': options.locale,
  }

  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json;charset=UTF-8'
  }
  if (options.operator?.trim()) {
    headers['X-User-Name'] = options.operator.trim()
  }

  try {
    const response = await http.request<ApiResponse<T>>({
      url: path,
      method: options.method ?? 'GET',
      data: options.body,
      headers,
      signal: options.signal,
    })

    const payload = response.data
    if (payload && payload.errno !== 0 && payload.errno !== 1) {
      throw new ApiError(
        payload.errmsg || '请求失败',
        payload.errno,
        response.status,
      )
    }

    return payload?.data as T
  } catch (cause) {
    if (axios.isCancel(cause)) {
      throw new DOMException('Request aborted', 'AbortError')
    }
    if (cause instanceof ApiError) {
      throw cause
    }
    if (cause instanceof AxiosError) {
      const payload = cause.response?.data as ApiResponse<T> | undefined
      throw new ApiError(
        payload?.errmsg || cause.message || '请求失败',
        payload?.errno ?? -1,
        cause.response?.status ?? 0,
      )
    }
    throw new ApiError(
      cause instanceof Error ? cause.message : '无法连接后端服务',
    )
  }
}

/**
 * REST API 使用 Axios。
 *
 * SSE 需要读取浏览器 ReadableStream，后续 streamProducts 仍使用 fetch。
 */
export function apiUrl(path: string): string {
  return `${API_BASE_URL}${path}`
}