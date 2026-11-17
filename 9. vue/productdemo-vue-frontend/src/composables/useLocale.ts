import { shallowRef } from 'vue'
import type { LocaleCode } from '@/types/api'

const STORAGE_KEY = 'productdemo.locale'
const stored = localStorage.getItem(STORAGE_KEY)
const initial: LocaleCode = stored === 'en-US' ? 'en-US' : 'zh-CN'
const locale = shallowRef<LocaleCode>(initial)

document.documentElement.lang = locale.value

export const localeOptions: Array<{ value: LocaleCode; label: string }> = [
  { value: 'zh-CN', label: '中文' },
  { value: 'en-US', label: 'EN' },
]

export function useLocale() {
  function setLocale(next: LocaleCode) {
    locale.value = next
    localStorage.setItem(STORAGE_KEY, next)
    document.documentElement.lang = next
  }

  function toggleLocale() {
    setLocale(locale.value === 'zh-CN' ? 'en-US' : 'zh-CN')
  }

  return { locale, setLocale, toggleLocale, localeOptions }
}