<script setup lang="ts">
import { ref} from 'vue'

// 响应式状态
const count = ref(0)

// 用来修改状态、触发更新的函数
function increment() {
  count.value++
}

import { onMounted } from 'vue'

onMounted(() => {
  console.log(`the component is now mounted.`)
})

</script>

<template>
  <button CLASS="count" @click="increment">Count is: {{ count }}</button>
</template>

<style scoped>
.count {
  color: red;
  font-weight: bold;
}
</style>
