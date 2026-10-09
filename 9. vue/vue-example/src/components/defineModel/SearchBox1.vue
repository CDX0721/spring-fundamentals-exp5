<script setup lang="ts">
interface Props {
  placeholder?: string
  clearable?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: '请输入关键词',
  clearable: true
})

// 定义一个字符串类型的 v-model
const keyword = defineModel<string>({
  default: ''
})

function clearKeyword(): void {
  keyword.value = ''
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