<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <section class="not-found">
    <h2>404</h2>
    <p>页面不存在</p>
    <RouterLink to="/users">回到用户列表</RouterLink>
  </section>
</template>
