<script setup lang="ts">
import { useRouter } from 'vue-router'

// 路由表里写了 props: true，params 会自动变成组件 props
const props = defineProps<{ id: string }>()
const userId = Number(props.id)

const router = useRouter()

function goBack() {
  router.back()
}
</script>

<template>
  <section class="user-detail">
    <h2>用户详情</h2>
    <p>用户 ID：{{ userId }}</p>
    <button type="button" @click="goBack">返回</button>
  </section>
</template>
