import type { InjectionKey, Ref } from 'vue'

// 用户数据形状
export interface User {
  id: number
  name: string
  role: 'admin' | 'member'
}

// 上下文：既有“状态”，也有“动作”
export interface UserContext {
  currentUser: Ref<User>
  canManage: (user: User) => boolean
  removeUser: (id: number) => void
}

// 用 Symbol 做键，并带上类型
export const userKey: InjectionKey<UserContext> = Symbol('user')
