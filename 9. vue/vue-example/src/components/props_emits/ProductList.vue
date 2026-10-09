<script setup lang="ts">
import {computed, ref} from 'vue'
import ProductCard from './ProductCard.vue'
import type { Product } from '@/types/product'

interface CartItem {
  product: Product
  quantity: number
}

const products = ref<Product[]>([
  {
    id: 1,
    name: '牛油果吐司',
    price: 59.9,
    image:
        'https://images.unsplash.com/photo-1482049016688-2d3e1b311543?auto=format&fit=crop&w=800&q=80',
    stock: 12
  },
  {
    id: 2,
    name: '番茄意大利面',
    price: 69.9,
    image:
        'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?auto=format&fit=crop&w=800&q=80',
    stock: 5
  },
  {
    id: 3,
    name: '蔬菜沙拉',
    price: 79.9,
    image:
        'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=800&q=80',
    stock: 0
  }
])

const cartItems = ref<CartItem[]>([])

const totalQuantity = computed<number>(() => {
  return cartItems.value.reduce((total, item) => {
    return total + item.quantity
  }, 0)
})


function handleAdd(product: Product): void {
  const existingItem = cartItems.value.find(
      item => item.product.id === product.id
  )

  if (existingItem) {
    existingItem.quantity++
  } else {
    cartItems.value.push({
      product,
      quantity: 1
    })
  }
}
</script>

<template>
  <section>
    <h2>商品列表</h2>

    <div class="product-list">
      <ProductCard
          v-for="product in products"
          :key="product.id"
          :product="product"
          currency="￥"
          @add="handleAdd"
      />
    </div>

    <aside
        v-if="cartItems.length > 0"
        class="cart"
    >
      <h3>购物车</h3>

      <ul>
        <li
            v-for="item in cartItems"
            :key="item.product.id"
        >
          <span>{{ item.product.name }}</span>
          <strong>× {{ item.quantity }}</strong>
        </li>
      </ul>

      <p>商品总数：{{ totalQuantity }}</p>
    </aside>
  </section>
</template>

<style scoped>
.product-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.cart {
  width: 320px;
  margin-top: 24px;
  padding: 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background-color: #f5f7fa;
}

.cart ul {
  padding-left: 20px;
}

.cart li {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
}

</style>