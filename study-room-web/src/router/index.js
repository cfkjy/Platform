import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'HomeFilled' }
      },
      {
        path: 'store',
        name: 'Store',
        component: () => import('../views/store/index.vue'),
        meta: { title: '门店管理', icon: 'Shop' }
      },
      {
        path: 'area',
        name: 'Area',
        component: () => import('../views/area/index.vue'),
        meta: { title: '区域管理', icon: 'Grid' }
      },
      {
        path: 'seat',
        name: 'Seat',
        component: () => import('../views/seat/index.vue'),
        meta: { title: '座位管理', icon: 'Coordinate' }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('../views/reservation/index.vue'),
        meta: { title: '预约管理', icon: 'Tickets' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')
  if (to.path !== '/login' && !token) {
    return next('/login')
  }
  if (to.path === '/login' && token) {
    return next('/')
  }
  next()
})

export default router
