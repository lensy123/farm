import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { getStoredToken } from '@/utils/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { title: '登录', noAuth: true },
  },
  {
    path: '/',
    component: () => import('@/components/layout/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '首页概览', breadcrumb: '首页' },
      },
      {
        path: 'dish/list',
        name: 'DishList',
        component: () => import('@/views/menu/dish.vue'),
        meta: { title: '菜品列表', breadcrumb: '菜品管理 / 菜品列表' },
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/CategoryView.vue'),
        meta: { title: '分类管理', breadcrumb: '菜品管理 / 分类管理' },
      },
      {
        path: 'dish/category',
        redirect: '/category',
      },
      {
        path: 'order/list',
        name: 'OrderList',
        component: () => import('@/views/order/OrderListView.vue'),
        meta: { title: '堂食订单', breadcrumb: '订单管理 / 堂食订单' },
      },
      {
        path: 'order/reservation',
        name: 'OrderReservation',
        component: () => import('@/views/reservation/ReservationListView.vue'),
        meta: { title: '预订管理', breadcrumb: '订单管理 / 预订管理' },
      },
      {
        path: 'order/reservation/calendar',
        name: 'ReservationCalendar',
        component: () => import('@/views/reservation/ReservationCalendarView.vue'),
        meta: { title: '预订日历', breadcrumb: '订单管理 / 预订日历' },
      },
      {
        path: 'table',
        name: 'Table',
        component: () => import('@/views/table/TableView.vue'),
        meta: { title: '桌位管理' },
      },
      {
        path: 'review',
        name: 'Review',
        component: () => import('@/views/review/ReviewView.vue'),
        meta: { title: '评价管理' },
      },
      {
        path: 'banner',
        name: 'Banner',
        component: () => import('@/views/banner/BannerView.vue'),
        meta: { title: 'Banner 管理' },
      },
      {
        path: 'stat',
        name: 'Stat',
        component: () => import('@/views/stat/StatView.vue'),
        meta: { title: '数据统计' },
      },
      {
        path: 'config',
        name: 'Config',
        component: () => import('@/views/config/ConfigView.vue'),
        meta: { title: '系统配置' },
      },
    ],
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404View.vue'),
    meta: { title: '404', noAuth: true },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// ==========================================
// 路由守卫
// ==========================================
router.beforeEach((to, _from, next) => {
  const token = getStoredToken()

  if (to.meta.noAuth) {
    if (to.path === '/login' && token) {
      next('/dashboard')
      return
    }
    next()
    return
  }

  if (!token) {
    next('/login')
    return
  }

  next()
})

router.afterEach((to) => {
  const title = to.meta.title as string
  document.title = title ? `${title} - 柴火鸡管理后台` : '柴火鸡管理后台'
})

export default router
