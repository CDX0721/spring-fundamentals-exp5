<script setup lang="ts">
import { ref, computed } from 'vue'

const firstName = ref<string>('')
const lastName = ref<string>('')

const fullName = computed<string>(() => {
  return `${firstName.value} ${lastName.value}`
})
</script>

<template>
  <input v-model="firstName" placeholder="名" />
  <input v-model="lastName" placeholder="姓" />

  <p>全名：{{ fullName }}</p>
</template>