<script setup lang="ts">
import type { Product } from '@/types/product'

interface Props {
  product: Product
  currency?: string
}

const props = withDefaults(defineProps<Props>(), {
  currency: '¥'
})

const emit = defineEmits<{
  add: [product: Product]
}>()

function formatPrice(price: number): string {
  return `${props.currency}${price.toFixed(2)}`
}

function handleAdd(): void {
  props.product.stock--
  emit('add', props.product)
}
</script>

<template>
  <article class="product-card">
    <img
        :src="product.image"
        :alt="product.name"
    />

    <h3>{{ product.name }}</h3>

    <p class="price">
      {{ formatPrice(product.price) }}
    </p>

    <p>库存：{{ product.stock }}</p>

    <button
        :disabled="product.stock === 0"
        @click="handleAdd"
    >
      {{ product.stock > 0 ? '加入购物车' : '暂时缺货' }}
    </button>
  </article>
</template>

<style scoped>
.product-card {
  width: 240px;
  padding: 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
}

.product-card img {
  width: 100%;
  height: 140px;
  object-fit: cover;
}

.price {
  color: #e53935;
  font-weight: bold;
}
</style>