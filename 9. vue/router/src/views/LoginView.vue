<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { login } from '@/auth'

const route = useRoute()
const router = useRouter()

function handleLogin() {
  login()
  // 登录后回到来源页；没有 redirect 就回列表
  const redirect = String(route.query.redirect ?? '/users')
  router.replace(redirect)
}
</script>

<template>
  <section class="login">
    <h2>登录</h2>
    <button type="button" @click="handleLogin">以管理员身份登录</button>
  </section>
</template>
