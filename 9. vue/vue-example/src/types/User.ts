import type {InjectionKey, Ref} from "vue";

export interface User {
    id: number
    name: string
    email: string
    role: 'admin' | 'member'
}

// 上下文：既有“状态”，也有“动作”
export interface UserContext {
    currentUser: Ref<User>
    canManage: (user: User) => boolean
    removeUser: (id: number) => void
}

export interface ShortUserContext {
    currentUser: Ref<User>
    canManage: (user: User) => boolean
}

// Symbol 是 JavaScript 从 ES6 开始提供的一种原始类型（typeof 结果是 'symbol'）。它的核心特性是：每次调用都返回一个全新的、绝不会重复的值
// InjectionKey<T> 是 Vue 导出的一个 TypeScript 类型, 给一个 Symbol 键"贴上类型标签"，告诉 TypeScript"这个键对应的值是 T 类型"。
export const userKey: InjectionKey<UserContext> = Symbol('user')

export const shortUserKey: InjectionKey<ShortUserContext> = Symbol('user')