<script setup lang="ts">
import { computed, shallowRef, watch } from 'vue'
import AdminProductForm from '@/components/AdminProductForm.vue'
import EmptyState from '@/components/EmptyState.vue'
import {
  createProduct,
  deleteProduct,
  getAdminProduct,
  searchAdminProducts,
  updateProduct,
} from '@/api/products'
import { useLocale } from '@/composables/useLocale'
import { useOperator } from '@/composables/useOperator'
import { useProductSearch } from '@/composables/useProductSearch'
import type { AdminProduct, ProductPayload } from '@/types/api'
import { formatDate, formatMoney } from '@/utils/format'

const { locale } = useLocale()
const { operator, setOperator } = useOperator()
const shopId = shallowRef(10)
const { query, items, loading, error, refresh } = useProductSearch<AdminProduct>({
  fetcher: (value, signal) => searchAdminProducts(shopId.value, value, locale.value, signal),
})

const formOpen = shallowRef(false)
const editing = shallowRef<AdminProduct | null>(null)
const saving = shallowRef(false)
const formError = shallowRef('')
const actionMessage = shallowRef('')

const resultSummary = computed(() =>
  loading.value ? '正在读取…' : `${items.value.length} 个商品`,
)

watch([shopId, locale], () => refresh())

function startCreate() {
  editing.value = null
  formError.value = ''
  formOpen.value = true
}

async function startEdit(product: AdminProduct) {
  formError.value = ''
  formOpen.value = true
  editing.value = product
  try {
    editing.value = await getAdminProduct(shopId.value, product.id, locale.value)
  } catch (cause) {
    formError.value = cause instanceof Error ? cause.message : '读取商品失败'
  }
}

function closeForm() {
  formOpen.value = false
  editing.value = null
  formError.value = ''
}

async function saveProduct(payload: ProductPayload) {
  saving.value = true
  formError.value = ''
  actionMessage.value = ''
  setOperator(operator.value)

  try {
    if (editing.value) {
      await updateProduct(shopId.value, editing.value.id, payload, locale.value, operator.value)
      actionMessage.value = `商品 #${editing.value.id} 已更新。`
    } else {
      const created = await createProduct(shopId.value, payload, locale.value, operator.value)
      actionMessage.value = `商品 #${created.id} 已创建。`
    }
    closeForm()
    await refresh()
  } catch (cause) {
    formError.value = cause instanceof Error ? cause.message : '保存商品失败'
  } finally {
    saving.value = false
  }
}

async function removeProduct(product: AdminProduct) {
  if (!window.confirm(`确认删除“${product.name}”及其关联记录？`)) return
  actionMessage.value = ''
  try {
    await deleteProduct(shopId.value, product.id, locale.value, operator.value)
    actionMessage.value = `商品 #${product.id} 已删除。`
    if (editing.value?.id === product.id) closeForm()
    await refresh()
  } catch (cause) {
    actionMessage.value = cause instanceof Error ? cause.message : '删除商品失败'
  }
}
</script>

<template>
  <div class="space-y-8">
    <section class="overflow-hidden border border-ink/20 bg-paper-deep shadow-[8px_8px_0_0_#2a5bff]">
      <div class="grid gap-8 border-b border-ink/15 p-6 sm:p-8 lg:grid-cols-[1.1fr_0.9fr]">
        <div>
          <p class="text-xs font-bold tracking-[0.18em] text-cobalt">ADMIN / 商品管理</p>
          <h1 class="mt-4 font-display text-5xl font-bold leading-[0.95] tracking-tight sm:text-6xl">
            管理库存，<br />不丢掉上下文。
          </h1>
          <p class="mt-5 max-w-xl text-sm leading-7 text-muted">
            按店铺检索商品，在同一处完成创建、修改和删除。所有写操作通过当前操作者记录审计字段。
          </p>
        </div>

        <div class="grid content-end gap-3 sm:grid-cols-2">
          <label class="block">
            <span class="text-xs font-bold text-muted">店铺 ID</span>
            <input
              v-model.number="shopId"
              data-testid="admin-shop-id"
              type="number"
              min="0"
              class="mt-1 w-full border border-ink/20 bg-white px-3 py-3 font-display text-xl font-bold outline-none focus:border-cobalt"
            />
          </label>
          <label class="block">
            <span class="text-xs font-bold text-muted">操作者</span>
            <input
              :value="operator"
              data-testid="admin-operator"
              type="text"
              class="mt-1 w-full border border-ink/20 bg-white px-3 py-3 text-sm outline-none focus:border-cobalt"
              @input="setOperator(($event.target as HTMLInputElement).value)"
            />
          </label>
          <button
            type="button"
            data-testid="admin-create-product"
            class="border border-ink bg-cobalt px-4 py-3 font-display text-lg font-bold text-white hover:bg-ink"
            @click="startCreate"
          >
            + 新建商品
          </button>
          <button
            type="button"
            class="border border-ink/25 bg-white px-4 py-3 text-sm font-bold hover:border-ink"
            :disabled="loading"
            @click="refresh"
          >
            {{ loading ? '刷新中…' : '刷新列表' }}
          </button>
        </div>
      </div>

      <div class="grid gap-3 p-4 sm:grid-cols-[1fr_auto]">
        <input
          v-model="query"
          data-testid="admin-search"
          type="search"
          placeholder="按商品名称模糊搜索，留空读取全部"
          class="w-full border border-ink/20 bg-white px-4 py-3 outline-none focus:border-cobalt"
        />
        <div class="flex items-center gap-3 px-1 text-xs text-muted">
          <span>{{ resultSummary }}</span>
          <span aria-hidden="true">/</span>
          <span>shop {{ shopId }}</span>
        </div>
      </div>
    </section>

    <p v-if="actionMessage" data-testid="admin-action-message" role="status" class="border-l-4 border-cobalt bg-cobalt/10 px-4 py-3 text-sm text-ink">
      {{ actionMessage }}
    </p>
    <p v-if="error" role="alert" class="border-l-4 border-signal bg-signal/10 px-4 py-3 text-sm text-signal-dark">
      {{ error }}
    </p>

    <div class="grid gap-6 xl:grid-cols-[minmax(0,1fr)_390px]" :class="!formOpen && 'xl:grid-cols-1'">
      <section class="min-w-0 border border-ink/20 bg-white">
        <header class="flex items-center justify-between border-b border-ink/15 bg-ink px-5 py-4 text-paper">
          <h2 class="font-display text-2xl font-bold">商品记录</h2>
          <span class="text-xs text-paper/55">GET /shops/{{ shopId }}/products</span>
        </header>

        <div v-if="loading && items.length === 0" class="p-6 text-sm text-muted">正在读取商品…</div>
        <div v-else-if="items.length" class="divide-y divide-ink/10">
          <article v-for="product in items" :key="product.id" data-testid="admin-product-row" class="grid gap-4 px-5 py-4 hover:bg-paper/65 md:grid-cols-[minmax(0,1fr)_auto]">
            <button type="button" class="min-w-0 text-left" @click="startEdit(product)">
              <div class="flex flex-wrap items-center gap-2">
                <span class="border border-ink/15 bg-paper px-2 py-1 text-[11px] font-bold text-muted">#{{ product.id }}</span>
                <h3 class="truncate font-display text-xl font-bold">{{ product.name }}</h3>
              </div>
              <div class="mt-2 flex flex-wrap gap-x-5 gap-y-1 text-xs text-muted">
                <span>原价 {{ formatMoney(product.originalPrice) }}</span>
                <span>重量 {{ product.weight ?? '—' }}</span>
                <span>单位 {{ product.unit || '—' }}</span>
                <span>产地 {{ product.originPlace || '—' }}</span>
              </div>
              <p class="mt-2 text-[11px] text-muted">
                更新 {{ formatDate(product.gmtModified || product.gmtCreate) }}
                <span v-if="product.modifier">· {{ product.modifier }}</span>
              </p>
            </button>

            <div class="flex items-center gap-2">
              <button type="button" data-testid="admin-edit-product" class="border border-ink/20 px-3 py-2 text-xs font-bold hover:border-cobalt hover:text-cobalt" @click="startEdit(product)">编辑</button>
              <button type="button" data-testid="admin-delete-product" class="border border-signal/30 px-3 py-2 text-xs font-bold text-signal-dark hover:bg-signal hover:text-white" @click="removeProduct(product)">删除</button>
            </div>
          </article>
        </div>

        <div v-else class="p-5">
          <EmptyState title="当前没有商品" description="调整店铺 ID、清空搜索，或创建一个新商品。" action-label="新建商品" @action="startCreate" />
        </div>
      </section>

      <aside v-if="formOpen" class="rise-in h-fit xl:sticky xl:top-24">
        <AdminProductForm :product="editing" :saving="saving" :error="formError" @save="saveProduct" @cancel="closeForm" />
      </aside>
    </div>
  </div>
</template>