<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  modelValue: string
  placeholder?: string
  clearable?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: '请输入关键词',
  clearable: true
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const keyword = computed<string>({
  get() {
    return props.modelValue
  },

  set(value: string) {
    emit('update:modelValue', value)
  }
})

function clearKeyword(): void {
  emit('update:modelValue', '')
}
</script>

<template>
  <div class="search-box">
    <input
        v-model="keyword"
        type="text"
        :placeholder="placeholder"
    />

    <button
        v-if="clearable && keyword"
        type="button"
        @click="clearKeyword"
    >
      清除
    </button>
  </div>
</template>

<style scoped>
.search-box {
  display: flex;
  gap: 8px;
}

input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
}

button {
  padding: 8px 12px;
  cursor: pointer;
}
</style>