<script setup lang="ts">
import { reactive, shallowRef, watch } from 'vue'
import type { AdminProduct, ProductPayload } from '@/types/api'

const props = defineProps<{
  product: AdminProduct | null
  saving: boolean
  error: string
}>()

const emit = defineEmits<{
  save: [payload: ProductPayload]
  cancel: []
}>()

const localError = shallowRef('')
const form = reactive<ProductPayload>({
  name: '',
  originalPrice: null,
  weight: null,
  barcode: '',
  unit: '',
  originPlace: '',
})

watch(
  () => props.product,
  (product) => {
    localError.value = ''
    form.name = product?.name ?? ''
    form.originalPrice = product?.originalPrice ?? null
    form.weight = product?.weight ?? null
    form.barcode = product?.barcode ?? ''
    form.unit = product?.unit ?? ''
    form.originPlace = product?.originPlace ?? ''
  },
  { immediate: true },
)

function submit() {
  if (!form.name.trim()) {
    localError.value = '请输入商品名称。'
    return
  }

  localError.value = ''
  emit('save', {
    name: form.name.trim(),
    originalPrice: form.originalPrice,
    weight: form.weight,
    barcode: form.barcode.trim(),
    unit: form.unit.trim(),
    originPlace: form.originPlace.trim(),
  })
}
</script>

<template>
  <section class="border border-ink/20 bg-white shadow-[6px_6px_0_0_rgba(16,35,29,0.12)]">
    <header class="flex items-start justify-between gap-3 border-b border-ink/15 bg-ink px-5 py-4 text-paper">
      <div>
        <p class="text-[10px] font-bold tracking-[0.18em] text-lime">
          {{ product ? 'EDIT PRODUCT' : 'NEW PRODUCT' }}
        </p>
        <h2 class="mt-1 font-display text-2xl font-bold">
          {{ product ? `编辑 #${product.id}` : '上架新商品' }}
        </h2>
      </div>
      <button
        type="button"
        class="border border-paper/30 px-2 py-1 text-xs text-paper/75 hover:border-lime hover:text-lime"
        @click="emit('cancel')"
      >
        关闭
      </button>
    </header>

    <form class="space-y-4 p-5" @submit.prevent="submit">
      <label class="block">
        <span class="text-xs font-bold text-muted">商品名称</span>
        <input
          v-model="form.name"
          data-testid="product-name"
          type="text"
          maxlength="128"
          placeholder="例如：夏日柠檬茶"
          class="mt-1 w-full border border-ink/20 bg-paper/70 px-3 py-2.5 text-sm outline-none focus:border-ink"
        />
      </label>

      <div class="grid grid-cols-2 gap-3">
        <label class="block">
          <span class="text-xs font-bold text-muted">原价（分）</span>
          <input
            v-model.number="form.originalPrice"
            data-testid="product-original-price"
            type="number"
            min="0"
            class="mt-1 w-full border border-ink/20 bg-paper/70 px-3 py-2.5 text-sm outline-none focus:border-ink"
          />
        </label>
        <label class="block">
          <span class="text-xs font-bold text-muted">重量</span>
          <input
            v-model.number="form.weight"
            data-testid="product-weight"
            type="number"
            min="0"
            class="mt-1 w-full border border-ink/20 bg-paper/70 px-3 py-2.5 text-sm outline-none focus:border-ink"
          />
        </label>
      </div>

      <div class="grid grid-cols-2 gap-3">
        <label class="block">
          <span class="text-xs font-bold text-muted">单位</span>
          <input
            v-model="form.unit"
            data-testid="product-unit"
            type="text"
            maxlength="64"
            placeholder="盒 / 件 / 瓶"
            class="mt-1 w-full border border-ink/20 bg-paper/70 px-3 py-2.5 text-sm outline-none focus:border-ink"
          />
        </label>
        <label class="block">
          <span class="text-xs font-bold text-muted">条码</span>
          <input
            v-model="form.barcode"
            data-testid="product-barcode"
            type="text"
            maxlength="128"
            class="mt-1 w-full border border-ink/20 bg-paper/70 px-3 py-2.5 text-sm outline-none focus:border-ink"
          />
        </label>
      </div>

      <label class="block">
        <span class="text-xs font-bold text-muted">产地</span>
        <input
          v-model="form.originPlace"
          data-testid="product-origin-place"
          type="text"
          maxlength="128"
          placeholder="例如：福建厦门"
          class="mt-1 w-full border border-ink/20 bg-paper/70 px-3 py-2.5 text-sm outline-none focus:border-ink"
        />
      </label>

      <p v-if="localError || error" role="alert" class="border-l-4 border-signal bg-signal/10 px-3 py-2 text-sm text-signal-dark">
        {{ localError || error }}
      </p>

      <button
        type="submit"
        data-testid="product-save"
        :disabled="saving"
        class="w-full border border-ink bg-signal px-4 py-3 font-display text-lg font-bold text-white transition-colors hover:bg-ink disabled:cursor-not-allowed disabled:opacity-55"
      >
        {{ saving ? '正在保存…' : product ? '保存修改' : '创建商品' }}
      </button>
    </form>
  </section>
</template>