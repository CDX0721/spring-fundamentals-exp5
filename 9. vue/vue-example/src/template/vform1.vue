<script setup lang="ts">
import { ref } from 'vue'

const username = ref<string>('')
</script>

<template>
  <input
      v-model="username"
      type="text"
      placeholder="请输入用户名"
  />

  <p>你好，{{ username }}</p>
</template>