<script setup lang="ts">
import { reactive, ref } from 'vue'
import UserTable from '@/components/slot/UserTable.vue'
import type {User} from "@/types/User.ts";


const users = ref<User[]>([
  {
    id: 1,
    name: '张三',
    email: 'zhangsan@example.com',
    role: 'admin'
  },
  {
    id: 2,
    name: '李四',
    email: 'lisi@example.com',
    role: 'member'
  },
  {
    id: 3,
    name: '张伟',
    email: 'zhangwei@example.com',
    role: 'member'
  }
])

const editingUser = ref<User | null>(null)

const editForm = reactive<User>({
  id: 0,
  name: '',
  email: '',
  role: 'member'
})

function startEdit(user: User): void {
  editingUser.value = user
  editForm.name = user.name
  editForm.email = user.email
  editForm.role = user.role
}

function saveEdit(): void {
  const user = editingUser.value

  if (!user) {
    return
  }

  const name = editForm.name.trim()
  const email = editForm.email.trim()
  const role = editForm.role

  if (!name || !email) {
    return
  }

  const targetUser = users.value.find(
      item => item.id === user.id
  )

  if (!targetUser) {
    return
  }

  targetUser.name = name
  targetUser.email = email
  targetUser.role = role

  cancelEdit()
}

function cancelEdit(): void {
  editingUser.value = null
  editForm.name = ''
  editForm.email = ''
  editForm.role = "member"
}

function removeUser(user: User): void {
  const confirmed = window.confirm(
      `确定删除用户“${user.name}”吗？`
  )

  if (!confirmed) {
    return
  }

  users.value = users.value.filter(
      item => item.id !== user.id
  )

  if (editingUser.value?.id === user.id) {
    cancelEdit()
  }
}
</script>

<template>
  <section>
    <h2>用户列表</h2>

    <UserTable :users="users">
      <template #row-actions="{ user }">
        <button
            type="button"
            @click="startEdit(user)"
        >
          修改
        </button>

        <button
            type="button"
            class="delete-button"
            @click="removeUser(user)"
        >
          删除
        </button>
      </template>
    </UserTable>

    <form
        v-if="editingUser"
        class="edit-form"
        @submit.prevent="saveEdit"
    >
      <h3>修改用户：{{ editingUser.name }}</h3>

      <label>
        姓名：
        <input
            v-model="editForm.name"
            type="text"
            required
        />
      </label>

      <label>
        邮箱：
        <input
            v-model="editForm.email"
            type="email"
            required
        />
      </label>

      <label>
        角色：
        <select v-model="editForm.role">
          <option value="admin">管理员</option>
          <option value="member">访客</option>
        </select>
      </label>

      <div class="form-actions">
        <button type="submit">
          保存
        </button>

        <button
            type="button"
            @click="cancelEdit"
        >
          取消
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
button {
  padding: 6px 12px;
  cursor: pointer;
}

.delete-button {
  margin-left: 8px;
  color: #d32f2f;
}

.edit-form {
  width: 360px;
  margin-top: 24px;
  padding: 20px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
}

.edit-form label {
  display: block;
  margin-bottom: 16px;
}

.edit-form input {
  width: 100%;
  margin-top: 6px;
  padding: 8px 10px;
  box-sizing: border-box;
}

.edit-form select {
  width: 100%;
  margin-top: 6px;
  padding: 8px 10px;
  box-sizing: border-box;
}


.form-actions {
  display: flex;
  gap: 12px;
}
</style>