<script setup lang="ts">
import { reactive } from 'vue'

interface UserForm {
  name: string
  email: string
  active: boolean
}

const form = reactive<UserForm>({
  name: '',
  email: '',
  active: false
})
form.name = "hello"
</script>

<template>
  <form>
    <input
        v-model="form.name"
        type="text"
        placeholder="姓名"
    />

    <input
        v-model="form.email"
        type="email"
        placeholder="邮箱"
    />

    <label>
      <input
          v-model="form.active"
          type="checkbox"
      />
      启用账号
    </label>

    <p>姓名：{{ form.name }}</p>
    <p>邮箱：{{ form.email }}</p>
    <p>状态：{{ form.active ? '已启用' : '已禁用' }}</p>
  </form>
</template>