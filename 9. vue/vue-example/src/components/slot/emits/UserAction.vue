<script setup lang="ts">
import {inject} from "vue";
import {shortUserKey, type User} from "@/types/User.ts";
const props = defineProps<{ user: User }>()

const { currentUser, canManage } = inject(shortUserKey)!

const emit = defineEmits<{
  edit: [user: User]
  delete: [user: User]
}>()

function handleEdit(): void {
    emit("edit", props.user)
}

function handleDel(): void {
  emit("delete", props.user)
}

</script>

<template>
  <button
      type="button"
      v-if="canManage(props.user)"
      @click="handleEdit"
  >
    修改
  </button>

  <button
      type="button"
      v-if="canManage(props.user)"
      class="delete-button"
      @click="handleDel"
  >
    删除
  </button>
</template>
