import { createRouter, createWebHistory } from 'vue-router'
import { isLoggedIn } from '@/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/users' },
    { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue') },
    {
      path: '/users',
      component: () => import('@/layouts/UserLayout.vue'),
      children: [
        { path: '', name: 'user-list', component: () => import('@/views/UserListView.vue') },
        // 注意：/users/new 要写在 :id 前面，否则会被当成 id = "new"
        {
          path: 'new',
          name: 'user-create',
          component: () => import('@/views/UserCreateView.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: ':id',
          name: 'user-detail',
          component: () => import('@/views/UserDetailView.vue'),
          props: true, // 把 params 变成组件 props
        },
      ],
    },
    { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFoundView.vue') },
  ],
})

// 全局前置守卫：需要登录的页面统一拦截
router.beforeEach((to) => {
  if (to.meta.requiresAuth && !isLoggedIn.value) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
})

export default router
