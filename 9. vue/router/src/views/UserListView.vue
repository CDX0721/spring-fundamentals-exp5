<script setup lang="ts">
import { ref, provide } from 'vue'
import { userKey, type User } from '@/context/user'
import UserTable from '@/components/UserTable.vue'

// 当前登录用户
const currentUser = ref<User>({ id: 1, name: '邱明', role: 'admin' })

// 用户列表
const users = ref<User[]>([
  { id: 2, name: '张三', role: 'member' },
  { id: 3, name: '李四', role: 'member' },
])

// 权限判断：管理员可以管理“别人”，但不能删自己
function canManage(user: User): boolean {
  return currentUser.value.role === 'admin' && user.id !== currentUser.value.id
}

// 删除用户
function removeUser(id: number): void {
  users.value = users.value.filter(u => u.id !== id)
}

// 把状态 + 动作一起提供下去（后面的 UserActions 会 inject）
provide(userKey, { currentUser, canManage, removeUser })
</script>

<template>
  <section class="user-list">
    <h2>用户列表</h2>
    <UserTable :users="users" />
  </section>
</template>
