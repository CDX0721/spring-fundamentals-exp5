<script setup lang="ts">
import { ref, provide } from 'vue'
import { userKey, type User } from '@/types/User'
import UserTable from './UserTable.vue'

// 当前登录用户
const currentUser = ref<User>({
  id: 1,
  name: '张三',
  email: 'zhangsan@example.com',
  role: 'admin',
})

// 用户列表
const users = ref<User[]>([
  {
    id: 1,
    name: '张三',
    email: 'zhangsan@example.com',
    role: "admin"
  },
  {
    id: 2,
    name: '李四',
    email: 'lisi@example.com',
    role: "member"
  },
  {
    id: 3,
    name: '张伟',
    email: 'zhangwei@example.com',
    role: "member"
  }
])

// 权限判断：管理员可以管理“别人”，但不能删自己
function canManage(user: User): boolean {
  return currentUser.value.role === 'admin' && user.id !== currentUser.value.id
}

// 删除用户
function removeUser(id: number): void {
  users.value = users.value.filter(u => u.id !== id)
}

// 状态 + 动作一起提供下去
provide(userKey, {
  currentUser,
  canManage,
  removeUser,
})
</script>

<template>
  <section class="user-list">
    <h2>用户管理</h2>
    <UserTable :users="users" />
  </section>
</template>