<script setup lang="ts">
import type { User } from '@/types/User'
import UserRow from './UserRow.vue'

// 中间层：只接收 users，不关心权限与删除动作
defineProps<{ users: User[] }>()
</script>

<template>
  <table>
    <UserRow v-for="user in users" :key="user.id" :user="user" />
  </table>
</template>