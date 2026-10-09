<script setup lang="ts">
import { inject } from 'vue'
import { userKey, type User } from '@/context/user'

const props = defineProps<{ user: User }>()

// 不接收权限 props、不转发 emit，直接注入上下文
const { canManage, removeUser } = inject(userKey)!

// 若不确定祖先一定 provide，可以给默认值：
// const ctx = inject(userKey, fallbackCtx)
</script>

<template>
  <button
    v-if="canManage(props.user)"
    type="button"
    @click="removeUser(props.user.id)"
  >
    删除
  </button>
  <span v-else class="muted">无权限</span>
</template>
