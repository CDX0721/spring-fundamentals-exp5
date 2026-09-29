<script setup lang="ts">
import { ref } from 'vue'

type Status = 'loading' | 'success' | 'error'

const status = ref<Status>('loading')

const statusList: Status[] = [
  'loading',
  'success',
  'error'
]

function toggleStatus(): void {
  const currentIndex = statusList.indexOf(status.value)
  const nextIndex = (currentIndex + 1) % statusList.length
  const next = statusList[nextIndex]

  if (next !== undefined) {
    status.value = next
  }
}


const isVisible = ref<boolean>(true)

function toggle(): void {
  isVisible.value = !isVisible.value
}
</script>

<template>
  <button @click="toggleStatus">
    当前状态：{{ status }}，点击切换
  </button>

  <p v-if="status === 'loading'">
    正在加载数据...
  </p>

  <p v-else-if="status === 'success'">
    数据加载成功。
  </p>

  <p v-else>
    数据加载失败，请重试。
  </p>

  <button @click="toggle">
    {{ isVisible ? '隐藏内容' : '显示内容' }}
  </button>

  <p v-show="isVisible">
    这段内容由 v-show 控制显示和隐藏。
  </p>
</template>