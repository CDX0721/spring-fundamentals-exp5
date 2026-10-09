<script setup lang="ts">
import { ref } from 'vue'

type Role = 'admin' | 'editor' | 'viewer'

const role = ref<Role>('viewer')
</script>

<template>
  <select v-model="role">
    <option value="admin">管理员</option>
    <option value="editor">编辑者</option>
    <option value="viewer">访客</option>
  </select>

  <p>当前角色：{{ role }}</p>
</template>