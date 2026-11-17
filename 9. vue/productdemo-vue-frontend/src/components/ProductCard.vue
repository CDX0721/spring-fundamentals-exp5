<script setup lang="ts">
import { computed } from 'vue'
import type { CustomerProduct } from '@/types/api'
import { catalogTone, formatMoney } from '@/utils/format'

const props = defineProps<{ product: CustomerProduct }>()
const emit = defineEmits<{ select: [product: CustomerProduct] }>()

const tone = computed(() => catalogTone(props.product.id))
const initial = computed(() => props.product.name.trim().slice(0, 1) || '货')
const price = computed(() => props.product.price ?? props.product.originalPrice)
</script>

<template>
  <article class="group relative h-full">
    <button
      type="button"
      data-testid="product-card"
      class="flex h-full w-full flex-col overflow-hidden border border-ink/20 bg-white text-left shadow-[5px_5px_0_0_rgba(16,35,29,0.12)] transition duration-200 hover:-translate-y-1 hover:border-ink hover:shadow-[8px_8px_0_0_#10231d]"
      @click="emit('select', product)"
    >
      <div class="relative flex h-36 w-full items-end justify-between overflow-hidden p-4" :style="{ backgroundColor: tone.background, color: tone.accent }">
        <span class="absolute -right-4 -top-8 font-display text-[9rem] font-bold leading-none opacity-[0.08]">{{ initial }}</span>
        <span class="relative font-display text-5xl font-bold">{{ initial }}</span>
        <span class="relative border border-current/30 bg-white/45 px-2 py-1 text-[11px] font-bold">
          #{{ product.id }}
        </span>
      </div>

      <div class="flex flex-1 flex-col p-4">
        <div class="flex items-start justify-between gap-3">
          <h2 class="line-clamp-2 font-display text-xl font-bold leading-tight">{{ product.name }}</h2>
          <span class="shrink-0 text-xs text-muted">{{ product.unit || '件' }}</span>
        </div>

        <div class="mt-4 flex items-end justify-between gap-3 border-t border-ink/10 pt-3">
          <div>
            <p class="text-[10px] font-bold tracking-[0.16em] text-muted">ACTIVE PRICE</p>
            <p class="mt-1 font-display text-2xl font-bold text-ink">{{ formatMoney(price) }}</p>
          </div>
          <div class="text-right text-xs text-muted">
            <p>库存 {{ product.quantity ?? '—' }}</p>
            <p v-if="product.originPlace" class="mt-1">{{ product.originPlace }}</p>
          </div>
        </div>
      </div>
    </button>
  </article>
</template>