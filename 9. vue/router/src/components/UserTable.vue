<script setup lang="ts">
import type { User } from '@/context/user'
import UserRow from '@/components/UserRow.vue'

// 中间层：只接收 users，不关心权限与删除动作
defineProps<{ users: User[] }>()
</script>

<template>
  <table class="user-table">
    <thead>
      <tr>
        <th>姓名</th>
        <th>角色</th>
        <th>操作</th>
      </tr>
    </thead>
    <tbody>
      <UserRow v-for="user in users" :key="user.id" :user="user" />
    </tbody>
  </table>
</template>
