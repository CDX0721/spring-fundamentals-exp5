import { shallowRef } from 'vue'

const STORAGE_KEY = 'productdemo.operator'
const operator = shallowRef(localStorage.getItem(STORAGE_KEY) || 'admin2')

export function useOperator() {
  function setOperator(value: string) {
    operator.value = value.trim() || 'admin2'
    localStorage.setItem(STORAGE_KEY, operator.value)
  }

  return { operator, setOperator }
}