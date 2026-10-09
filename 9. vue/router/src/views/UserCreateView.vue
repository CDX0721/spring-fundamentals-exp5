<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const name = ref('')

function handleSubmit() {
  // 真实项目里这里调用接口创建用户
  router.push({ name: 'user-list' })
}
</script>

<template>
  <section class="user-create">
    <h2>新建用户</h2>
    <input v-model="name" placeholder="请输入姓名" />
    <button type="button" @click="handleSubmit">保存</button>
  </section>
</template>
