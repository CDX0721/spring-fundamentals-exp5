<script setup lang="ts">
import { ref } from 'vue'

interface User {
  id: number
  name: string
  email: string
  active: boolean
}

const users = ref<User[]>([
  {
    id: 1,
    name: '张三',
    email: 'zhangsan@example.com',
    active: true
  },
  {
    id: 2,
    name: '李四',
    email: 'lisi@example.com',
    active: false
  },
  {
    id: 3,
    name: '王五',
    email: 'wangwu@example.com',
    active: true
  }
])
</script>

<template>
  <table class="user-table">
    <thead>
    <tr>
      <th>编号</th>
      <th>姓名</th>
      <th>邮箱</th>
      <th>状态</th>
    </tr>
    </thead>

    <tbody>
    <tr
        v-for="user in users"
        :key="user.id"
    >
      <td>{{ user.id }}</td>
      <td>{{ user.name }}</td>
      <td>{{ user.email }}</td>
      <td>
        {{ user.active ? '已启用' : '已禁用' }}
      </td>
    </tr>
    </tbody>
  </table>
</template>

<style scoped>
.user-table {
  width: 100%;
  border-collapse: collapse;
}

.user-table th,
.user-table td {
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  text-align: left;
}

.user-table th {
  background-color: #f5f7fa;
  font-weight: 600;
}

.user-table tbody tr:hover {
  background-color: #f5f9ff;
}
</style>
