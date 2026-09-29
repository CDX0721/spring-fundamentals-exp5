<script setup lang="ts">
interface Props {
  title: string
  count?: number
}

const props = withDefaults(defineProps<Props>(), {
  count: 0
})

function increment(): void {
  emit('change', props.count + 1)
}
</script>

<template>
  <button CLASS="count" @click="increment">
    {{ title }}: {{ count }}
  </button>

</template>

<style scoped>
.count {
  color: red;
  font-weight: bold;
}
</style>