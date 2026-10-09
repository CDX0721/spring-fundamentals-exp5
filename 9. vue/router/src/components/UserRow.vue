<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { User } from '@/context/user'
import UserActions from '@/components/UserActions.vue'

const props = defineProps<{ user: User }>()
const router = useRouter()

// 点击整行，跳转到用户详情
function openDetail() {
  router.push({ name: 'user-detail', params: { id: props.user.id } })
}
</script>

<template>
  <tr class="user-row" @click="openDetail">
    <td>{{ user.name }}</td>
    <td>{{ user.role }}</td>
    <!-- .stop 避免点“删除”时也触发整行的跳转 -->
    <td @click.stop>
      <UserActions :user="user" />
    </td>
  </tr>
</template>
