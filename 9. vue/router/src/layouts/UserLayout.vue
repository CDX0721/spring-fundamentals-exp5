<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="user-layout">
    <aside class="sidebar">
      <h3>用户管理</h3>
      <nav>
        <RouterLink to="/users">用户列表</RouterLink>
        <RouterLink to="/users/new">新建用户</RouterLink>
      </nav>
    </aside>

    <section class="content">
      <!-- 子路由在这里渲染 -->
      <RouterView />
    </section>
  </div>
</template>
