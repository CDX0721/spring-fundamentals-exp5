<script setup lang="ts">
import { computed, onScopeDispose, shallowRef, watch } from 'vue'
import EmptyState from '@/components/EmptyState.vue'
import ProductCard from '@/components/ProductCard.vue'
import { getProduct, searchProducts, streamProducts } from '@/api/products'
import { useLocale } from '@/composables/useLocale'
import { useProductSearch } from '@/composables/useProductSearch'
import type { CustomerProduct } from '@/types/api'
import { formatMoney } from '@/utils/format'

const { locale } = useLocale()
const { query, items, loading, error, lastQuery } = useProductSearch<CustomerProduct>({
  fetcher: (value, signal) => searchProducts(value, locale.value, signal),
})

const selected = shallowRef<CustomerProduct | null>(null)
const detailLoading = shallowRef(false)
const detailError = shallowRef('')
const streaming = shallowRef(false)
const streamed = shallowRef<CustomerProduct[]>([])
const streamError = shallowRef('')
let streamController: AbortController | undefined

const resultLabel = computed(() => (lastQuery.value ? `“${lastQuery.value}”` : '全部商品'))
const hasStreamResults = computed(() => streamed.value.length > 0)

watch(locale, () => {
  if (streaming.value) stopStream()
})

async function openProduct(product: CustomerProduct) {
  selected.value = product
  detailLoading.value = true
  detailError.value = ''
  try {
    selected.value = await getProduct(product.id, locale.value)
  } catch (cause) {
    detailError.value = cause instanceof Error ? cause.message : '读取商品详情失败'
  } finally {
    detailLoading.value = false
  }
}

function clearSearch() {
  query.value = ''
}

function stopStream() {
  streamController?.abort()
  streamController = undefined
  streaming.value = false
}

async function toggleStream() {
  if (streaming.value) {
    stopStream()
    return
  }
  streamed.value = []
  streamError.value = ''
  streaming.value = true
  streamController = new AbortController()
  try {
    await streamProducts(query.value, locale.value, (product) => {
      if (!streamed.value.some((item) => item.id === product.id)) {
        streamed.value = [...streamed.value, product]
      }
    }, streamController.signal)
  } catch (cause) {
    if (!(cause instanceof DOMException && cause.name === 'AbortError')) {
      streamError.value = cause instanceof Error ? cause.message : '流式请求失败'
    }
  } finally {
    streaming.value = false
  }
}

onScopeDispose(stopStream)
</script>
<template>
  <div class="space-y-8">
    <section class="rise-in overflow-hidden border border-ink/20 bg-ink text-paper shadow-[8px_8px_0_0_#ff5a36]">
      <div class="grid gap-8 p-6 sm:p-8 lg:grid-cols-[1.1fr_0.9fr] lg:p-10">
        <div>
          <p class="text-xs font-bold tracking-[0.18em] text-lime">PUBLIC CATALOG / 公开目录</p>
          <h1 class="mt-4 max-w-3xl font-display text-5xl font-bold leading-[0.98] tracking-tight sm:text-6xl">
            把库存，<br />翻成一张<br />清晰的地图。
          </h1>
          <p class="mt-5 max-w-xl text-sm leading-7 text-paper/70">
            搜索商品名称即可查看当前活动价格、库存和关联商品。搜索框留空会读取当前数据库中的商品。
          </p>
        </div>

        <div class="self-end">
          <label class="block">
            <span class="text-xs font-bold text-paper/60">商品名称</span>
            <div class="mt-2 flex border border-paper/25 bg-paper/10">
              <input
                v-model="query"
                data-testid="catalog-search"
                type="search"
                placeholder="输入名称，留空浏览全部"
                class="min-w-0 flex-1 bg-transparent px-4 py-4 text-lg text-paper placeholder:text-paper/35 focus:outline-none"
              />
              <button
                v-if="query"
                type="button"
                class="border-l border-paper/20 px-4 text-sm text-paper/65 hover:bg-paper/10 hover:text-white"
                aria-label="清空搜索"
                @click="clearSearch"
              >清空</button>
            </div>
          </label>

          <div class="mt-3 flex flex-wrap items-center gap-2">
            <button
              type="button"
              data-testid="stream-toggle"
              class="border px-3 py-2 text-xs font-bold transition-colors"
              :class="streaming ? 'border-signal bg-signal text-white' : 'border-lime/60 text-lime hover:bg-lime hover:text-ink'"
              @click="toggleStream"
            >{{ streaming ? '停止实时流' : '打开实时流' }}</button>
            <span class="text-xs text-paper/45">结果范围：{{ resultLabel }}</span>
          </div>
        </div>
      </div>
    </section>

    <p v-if="streamError" role="alert" class="border-l-4 border-signal bg-signal/10 px-4 py-3 text-sm text-signal-dark">
      {{ streamError }}
    </p>

    <section v-if="hasStreamResults" data-testid="stream-results" class="border border-ink/15 bg-white/65 p-4">
      <div class="mb-3 flex items-center justify-between">
        <h2 class="font-display text-lg font-bold">实时流预览</h2>
        <span class="text-xs text-muted">{{ streamed.length }} 条</span>
      </div>
      <div class="flex gap-3 overflow-x-auto pb-2">
        <article v-for="item in streamed" :key="`stream-${item.id}`" class="min-w-48 border border-ink/15 bg-paper px-3 py-2">
          <p class="truncate text-sm font-bold">{{ item.name }}</p>
          <p class="mt-1 text-xs text-muted">#{{ item.id }} · {{ formatMoney(item.price) }}</p>
        </article>
      </div>
    </section>
    <div class="grid gap-6 xl:grid-cols-[minmax(0,1fr)_360px]" :class="!selected && 'xl:grid-cols-1'">
      <section class="min-w-0">
        <div class="mb-5 flex flex-wrap items-end justify-between gap-3 border-b border-ink/20 pb-3">
          <div>
            <h2 class="font-display text-3xl font-bold">商品目录</h2>
            <p class="mt-1 text-sm text-muted">{{ loading ? '正在读取商品…' : `共 ${items.length} 个结果` }}</p>
          </div>
          <p v-if="lastQuery" class="text-xs text-muted">当前关键词：{{ lastQuery }}</p>
        </div>

        <p v-if="error" role="alert" class="mb-5 border-l-4 border-signal bg-signal/10 px-4 py-3 text-sm text-signal-dark">
          {{ error }}
        </p>

        <div v-if="loading && items.length === 0" class="grid gap-5 sm:grid-cols-2 2xl:grid-cols-3">
          <div v-for="index in 6" :key="index" class="h-72 animate-pulse border border-ink/10 bg-white/60" />
        </div>

        <div v-else-if="items.length" class="grid gap-5 sm:grid-cols-2 2xl:grid-cols-3">
          <ProductCard v-for="product in items" :key="product.id" :product="product" @select="openProduct" />
        </div>

        <EmptyState
          v-else
          title="没有找到商品"
          description="尝试缩短关键词，或者清空搜索读取当前数据库中的全部商品。"
          action-label="清空搜索"
          @action="clearSearch"
        />
      </section>

      <aside v-if="selected" data-testid="product-detail" class="rise-in h-fit border border-ink/20 bg-white shadow-[6px_6px_0_0_#10231d] xl:sticky xl:top-24">
        <header class="flex items-start justify-between gap-3 border-b border-ink/15 bg-lime px-5 py-4">
          <div>
            <p class="text-[10px] font-bold tracking-[0.16em] text-ink/60">PRODUCT DETAIL</p>
            <h2 class="mt-1 font-display text-2xl font-bold leading-tight">{{ selected.name }}</h2>
          </div>
          <button type="button" class="border border-ink/25 px-2 py-1 text-xs font-bold hover:bg-ink hover:text-lime" @click="selected = null">关闭</button>
        </header>

        <div class="space-y-5 p-5">
          <p v-if="detailLoading" class="text-sm text-muted">正在刷新详情…</p>
          <p v-if="detailError" role="alert" class="text-sm text-signal-dark">{{ detailError }}</p>

          <div class="grid grid-cols-2 gap-3">
            <div class="border border-ink/10 bg-paper px-3 py-3">
              <p class="text-[10px] font-bold tracking-[0.12em] text-muted">ACTIVE PRICE</p>
              <p class="mt-1 font-display text-2xl font-bold">{{ formatMoney(selected.price ?? selected.originalPrice) }}</p>
            </div>
            <div class="border border-ink/10 bg-paper px-3 py-3">
              <p class="text-[10px] font-bold tracking-[0.12em] text-muted">STOCK</p>
              <p class="mt-1 font-display text-2xl font-bold">{{ selected.quantity ?? '—' }}</p>
            </div>
          </div>
          <dl class="space-y-2 text-sm">
            <div class="flex justify-between gap-4 border-b border-ink/10 pb-2">
              <dt class="text-muted">商品编号</dt><dd class="font-semibold">#{{ selected.id }}</dd>
            </div>
            <div class="flex justify-between gap-4 border-b border-ink/10 pb-2">
              <dt class="text-muted">店铺</dt><dd class="font-semibold">{{ selected.shopId ?? '—' }}</dd>
            </div>
            <div class="flex justify-between gap-4 border-b border-ink/10 pb-2">
              <dt class="text-muted">原价</dt><dd class="font-semibold">{{ formatMoney(selected.originalPrice) }}</dd>
            </div>
            <div class="flex justify-between gap-4 border-b border-ink/10 pb-2">
              <dt class="text-muted">单位 / 重量</dt><dd class="font-semibold">{{ selected.unit || '—' }} · {{ selected.weight ?? '—' }}</dd>
            </div>
            <div class="flex justify-between gap-4 border-b border-ink/10 pb-2">
              <dt class="text-muted">产地</dt><dd class="font-semibold">{{ selected.originPlace || '—' }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="text-muted">条码</dt><dd class="truncate font-semibold">{{ selected.barcode || '—' }}</dd>
            </div>
          </dl>

          <div v-if="selected.otherProduct?.length">
            <h3 class="font-display text-lg font-bold">关联商品</h3>
            <div class="mt-2 flex flex-wrap gap-2">
              <button
                v-for="related in selected.otherProduct"
                :key="related.id"
                type="button"
                class="border border-ink/15 bg-paper px-2.5 py-1.5 text-xs font-semibold hover:border-signal hover:text-signal-dark"
                @click="openProduct(related)"
              >{{ related.name }}</button>
            </div>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>