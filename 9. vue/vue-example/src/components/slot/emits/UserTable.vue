<script setup lang="ts">

import type {User} from "@/types/User.ts";

interface Props {
  users: User[]
}

defineProps<Props>()

// 用事件把「用户点了哪一行、点了哪个按钮」告诉父组件，父组件不再塞插槽内容
const emit = defineEmits<{
  edit: [user: User]
  delete: [user: User]
}>()
</script>

<template>
  <table>
    <tr
        v-for="user in users"
        :key="user.id"
    >
      <td>{{ user.name }}</td>
      <td>{{ user.email }}</td>
      <td>{{ user.role }}</td>
      <td>
        <button
            type="button"
            @click="emit('edit', user)"
        >
          修改
        </button>

        <button
            type="button"
            class="delete-button"
            @click="emit('delete', user)"
        >
          删除
        </button>
      </td>
    </tr>
  </table>
</template>

<style scoped>
/* 按钮现在由子组件自己渲染，所以按钮样式也要跟着搬到子组件里 */
button {
  padding: 6px 12px;
  cursor: pointer;
}

.delete-button {
  margin-left: 8px;
  color: #d32f2f;
}
</style>