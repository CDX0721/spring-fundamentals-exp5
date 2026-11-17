<script setup lang="ts">
defineProps<{
  title: string
  description: string
  actionLabel?: string
}>()

const emit = defineEmits<{ action: [] }>()
</script>

<template>
  <div class="border border-dashed border-ink/25 bg-white/45 px-6 py-14 text-center">
    <div class="mx-auto grid h-16 w-16 place-items-center bg-signal/10 font-display text-3xl text-signal">?</div>
    <h2 class="mt-5 font-display text-2xl font-bold">{{ title }}</h2>
    <p class="mx-auto mt-2 max-w-md text-sm leading-6 text-muted">{{ description }}</p>
    <button
      v-if="actionLabel"
      type="button"
      class="mt-5 border border-ink bg-ink px-4 py-2 text-sm font-bold text-paper hover:bg-signal hover:border-signal"
      @click="emit('action')"
    >
      {{ actionLabel }}
    </button>
  </div>
</template>