<script setup lang="ts">
import type { User } from '@/types/User'
import UserActions from './UserAction.vue'

// 中间层：只接收单个 user，继续往下传
defineProps<{ user: User }>()
</script>

<template>
  <tr>
    <td>{{ user.name }}</td>
    <td>{{ user.email }}</td>
    <td>{{ user.role }}</td>
    <td><UserActions :user="user" /></td>
  </tr>
</template>