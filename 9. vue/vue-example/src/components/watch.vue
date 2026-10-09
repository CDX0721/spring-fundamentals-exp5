<script setup lang="ts">
import { ref, watch } from 'vue'

interface Task {
  id: number
  title: string
  done: boolean
}

const tasks = ref<Task[]>([
  {
    id: 1,
    title: '学习 Vue 3',
    done: false
  },
  {
    id: 2,
    title: '学习 TypeScript',
    done: true
  }
])

const newTitle = ref<string>('')
const changeMessage = ref<string>('暂无变化')

function addTask(): void {
  const title = newTitle.value.trim()

  if (!title) {
    return
  }

  tasks.value.push({
    id: Date.now(),
    title,
    done: false
  })

  newTitle.value = ''
}

watch(
    tasks,
    (newTasks) => {
      const completedCount = newTasks.filter(
          task => task.done
      ).length

      changeMessage.value =
          `任务列表已更新：共 ${newTasks.length} 项，` +
          `已完成 ${completedCount} 项`
    },
    {
      deep: true
    }
)
</script>

<template>
  <div>
    <h2>任务列表</h2>

    <form @submit.prevent="addTask" >
      <input
          v-model="newTitle"
          placeholder="输入任务名称"
      />

      <button type="submit">
        添加任务
      </button>
    </form>

    <p class="change-message">
      {{ changeMessage }}
    </p>

    <ul>
      <li
          v-for="task in tasks"
          :key="task.id"
      >
        <label>
          <input
              v-model="task.done"
              type="checkbox"
          />

          {{ task.title }}
        </label>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.change-message {
  margin: 16px 0;
  padding: 12px;
  color: #3178c6;
  background-color: #eaf3fc;
  border: 1px solid #3178c6;
  border-radius: 6px;
}

ul {
  padding-left: 20px;
}

li {
  margin: 8px 0;
}
</style>