import { createRouter, createWebHashHistory } from 'vue-router'
import { authState, restoreAuth } from '../stores/auth'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/HomePage.vue'),
    },
    {
      path: '/category',
      name: 'category',
      component: () => import('../views/CategoryPage.vue'),
    },
    {
      path: '/hot',
      name: 'hot',
      component: () => import('../views/HotPage.vue'),
    },
    {
      path: '/detail/:id',
      name: 'detail',
      component: () => import('../views/DetailPage.vue'),
    },
    {
      path: '/settle/:id',
      name: 'settle',
      component: () => import('../views/SettlePage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/pay-result',
      name: 'pay-result',
      component: () => import('../views/PayResultPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/orders',
      name: 'orders',
      component: () => import('../views/OrderListPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/order/:id',
      name: 'order-detail',
      component: () => import('../views/OrderDetailPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue'),
      meta: { noAuth: true },
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/Profile.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/favorites',
      name: 'favorites',
      component: () => import('../views/FavoritesPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: () => import('../views/Home.vue'),
    },
  ],
})

// ============ 全局路由守卫 ============
router.beforeEach((to, _from, next) => {
  // 登录页不需要认证
  if (to.meta.noAuth) {
    // 已登录则跳转首页
    if (authState.isLoggedIn) {
      next('/')
      return
    }
    next()
    return
  }

  // 需要认证的路由
  if (to.meta.requiresAuth) {
    // 尝试从 localStorage 恢复登录态
    if (!authState.isLoggedIn) {
      restoreAuth()
    }
    // 仍未登录 → 跳转登录页
    if (!authState.isLoggedIn) {
      next('/login')
      return
    }
  }

  next()
})

export default router
