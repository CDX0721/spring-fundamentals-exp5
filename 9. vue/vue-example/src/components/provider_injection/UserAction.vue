<script setup lang="ts">
import { inject } from 'vue'
import { userKey, type User } from '@/types/User'

const props = defineProps<{ user: User }>()

// 直接注入上下文，类型自动推导为 UserContext
const { currentUser, canManage, removeUser } = inject(userKey)!

// 若不放心祖先一定 provide，可以给默认值：
// const ctx = inject(userKey, {
//   currentUser: ref({ id: 0, name: '', role: 'member' }),
//   canManage: () => false,
//   removeUser: () => {},
// })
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