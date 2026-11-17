<script setup lang="ts">
import { ref, computed } from 'vue'
import SearchBox from './SearchBox.vue'
import SearchBox1 from './SearchBox1.vue'
import type {User} from "@/types/User.ts";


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

const keyword = ref<string>('')

const filteredUsers = computed<User[]>(() => {
  const text = keyword.value.trim().toLowerCase()

  if (!text) {
    return users.value
  }

  return users.value.filter(user => {
    return (
        user.name.toLowerCase().includes(text) ||
        user.email.toLowerCase().includes(text)
    )
  })
})
</script>

<template>
  <section>
    <h2>用户列表</h2>

    <SearchBox1
        v-model="keyword"
        placeholder="搜索姓名或邮箱(defineModel)"
    />

<!--
    <SearchBox
        :model-value="keyword"
        placeholder="搜索姓名或邮箱"
        @update:model-value="keyword = $event"
    />
-->


    <p>搜索内容：{{ keyword }}</p>

    <ul>
      <li
          v-for="user in filteredUsers"
          :key="user.id"
      >
        {{ user.name }} - {{ user.email }} - {{user.role}}
      </li>
    </ul>
  </section>
</template>