<script setup lang="ts">
import { ref, computed } from 'vue'

interface User {
  id: number
  name: string
  active: boolean
}

const users = ref<User[]>([
  { id: 1, name: '张三', active: true },
  { id: 2, name: '李四', active: false },
  { id: 3, name: '王五', active: true }
])

const activeUsers = computed<User[]>(() => {
  return users.value.filter(user => user.active)
})
</script>

<template>
  <ul>
    <li
        v-for="user in activeUsers"
        :key="user.id"
    >
      {{ user.name }}
    </li>
  </ul>
</template>