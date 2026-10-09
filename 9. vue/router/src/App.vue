<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <nav class="top-nav">
    <RouterLink to="/users">用户管理</RouterLink>
    <RouterLink to="/login">登录</RouterLink>
  </nav>

  <main>
    <!-- 顶层路由出口 -->
    <RouterView />
  </main>
</template>
