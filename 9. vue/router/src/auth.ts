import { ref } from 'vue'

// 登录状态：模块级 ref，天然就是“单例”，不需要 Pinia
export const isLoggedIn = ref(false)

export function login() {
  isLoggedIn.value = true
}

export function logout() {
  isLoggedIn.value = false
}
