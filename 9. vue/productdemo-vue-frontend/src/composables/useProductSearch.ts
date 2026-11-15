import { onScopeDispose, shallowRef, watch } from 'vue'

interface UseProductSearchOptions<T> {
  fetcher: (query: string, signal: AbortSignal) => Promise<T[]>
  delay?: number
}

/**
 * 管理查询、取消请求、防抖和加载状态。
 */
export function useProductSearch<T>(options: UseProductSearchOptions<T>) {
  const query = shallowRef('')
  const items = shallowRef<T[]>([])
  const loading = shallowRef(false)
  const error = shallowRef('')
  const lastQuery = shallowRef('')

  let controller: AbortController | undefined
  let timer: ReturnType<typeof setTimeout> | undefined

  async function load(value = query.value) {
    controller?.abort()
    const current = new AbortController()
    controller = current
    loading.value = true
    error.value = ''

    try {
      const next = await options.fetcher(value, current.signal)
      if (!current.signal.aborted) {
        items.value = next
        lastQuery.value = value
      }
    } catch (cause) {
      if (cause instanceof DOMException && cause.name === 'AbortError') return
      if (!current.signal.aborted) {
        error.value = cause instanceof Error ? cause.message : '查询失败'
      }
    } finally {
      if (!current.signal.aborted) loading.value = false
    }
  }

  function refresh() {
    return load(query.value)
  }

  watch(
    query,
    (value, _oldValue, onCleanup) => {
      if (timer) clearTimeout(timer)
      timer = setTimeout(() => load(value), options.delay ?? 280)
      onCleanup(() => {
        if (timer) clearTimeout(timer)
      })
    },
    { immediate: true },
  )

  onScopeDispose(() => {
    if (timer) clearTimeout(timer)
    controller?.abort()
  })

  return { query, items, loading, error, lastQuery, refresh, load }
}