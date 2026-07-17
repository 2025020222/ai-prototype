import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router'
import { restoreLogin, clearLogin, adminAuthState } from '@/stores/adminAuth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginPage.vue'),
    meta: { title: '登录', noAuth: true },
  },
  {
    path: '/',
    redirect: '/products',
  },
  {
    path: '/products',
    name: 'ProductList',
    component: () => import('@/views/ProductListPage.vue'),
    meta: { title: '商品管理' },
  },
  {
    path: '/categories',
    name: 'CategoryList',
    component: () => import('@/views/CategoryListPage.vue'),
    meta: { title: '分类管理' },
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/OrderListPage.vue'),
    meta: { title: '订单管理' },
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetailPage.vue'),
    meta: { title: '订单详情' },
  },
  {
    path: '/account',
    name: 'Account',
    component: () => import('@/views/AccountPage.vue'),
    meta: { title: '修改密码' },
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

// ============ 路由守卫 ============
router.beforeEach((to, _from, next) => {
  // 登录页不需要认证
  if (to.meta.noAuth) {
    // 已登录则直接跳转首页
    if (adminAuthState.isLoggedIn) {
      next('/products')
      return
    }
    next()
    return
  }

  // 尝试恢复登录态（首次进入时 localStorage 可能有效）
  if (!adminAuthState.isLoggedIn) {
    restoreLogin()
  }

  // 未登录 → 跳转登录页
  if (!adminAuthState.isLoggedIn) {
    next('/login')
    return
  }

  // 已登录但缺少管理员信息（从其他 tab 恢复等情况），尝试先跳过
  next()
})

export default router
