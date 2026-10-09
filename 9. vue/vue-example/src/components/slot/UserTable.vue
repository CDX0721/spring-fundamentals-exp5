<script setup lang="ts">

import type {User} from "@/types/User.ts";

interface Props {
  users: User[]
}

defineProps<Props>()

defineSlots<{
  'row-actions'(props: { user: User }): any
}>()
</script>

<template>
  <tr
      v-for="user in users"
      :key="user.id"
  >
    <td>{{ user.name }}</td>
    <td>{{ user.email }}</td>
    <td>{{ user.role }}</td>
    <td>
      <slot
          name="row-actions"
          :user="user"
      />
    </td>
  </tr>
</template>