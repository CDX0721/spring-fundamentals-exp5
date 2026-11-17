<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { useLocale } from '@/composables/useLocale'

const route = useRoute()
const { locale, setLocale, localeOptions } = useLocale()
const isCatalog = computed(() => route.path === '/')
</script>

<template>
  <div class="min-h-screen text-ink">
    <header class="sticky top-0 z-30 border-b border-ink/15 bg-paper/90 backdrop-blur-md">
      <div class="mx-auto flex max-w-[1440px] items-center gap-5 px-4 py-3 sm:px-6 lg:px-8">
        <RouterLink to="/" class="group flex items-center gap-3">
          <span class="grid h-11 w-11 place-items-center bg-ink font-display text-xl text-lime transition-transform group-hover:-rotate-3">
            货
          </span>
          <span class="leading-none">
            <span class="block font-display text-2xl font-bold tracking-tight">货架</span>
            <span class="mt-1 block text-[10px] font-semibold tracking-[0.2em] text-muted">PRODUCT ATLAS</span>
          </span>
        </RouterLink>

        <nav class="ml-auto flex items-center gap-1 border border-ink/15 bg-white/55 p-1" aria-label="主导航">
          <RouterLink
            to="/"
            class="px-3 py-2 text-sm font-semibold transition-colors"
            :class="isCatalog ? 'bg-ink text-paper' : 'text-muted hover:bg-white hover:text-ink'"
          >
            商品目录
          </RouterLink>
          <RouterLink
            to="/admin"
            class="px-3 py-2 text-sm font-semibold transition-colors"
            :class="!isCatalog ? 'bg-ink text-paper' : 'text-muted hover:bg-white hover:text-ink'"
          >
            管理台
          </RouterLink>
        </nav>

        <div class="flex items-center border border-ink/15 bg-white/55 p-1" aria-label="语言">
          <button
            v-for="option in localeOptions"
            :key="option.value"
            :data-testid="`locale-${option.value}`"
            type="button"
            class="px-2.5 py-1.5 text-xs font-bold transition-colors"
            :class="locale === option.value ? 'bg-signal text-white' : 'text-muted hover:text-ink'"
            @click="setLocale(option.value)"
          >
            {{ option.label }}
          </button>
        </div>
      </div>
    </header>

    <main class="mx-auto max-w-[1440px] px-4 py-8 sm:px-6 lg:px-8">
      <slot />
    </main>

    <footer class="border-t border-ink/10 px-4 py-8 text-center text-xs text-muted">
      货架 Product Atlas · Vue 3 + WebFlux + R2DBC
    </footer>
  </div>
</template>