import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    component: () => import('../views/login/index.vue')
  },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        component: () => import('../views/home/index.vue')
      },
      {
        path: 'orders',
        component: () => import('../views/orders/index.vue'),
        meta: { auth: true }
      },
      {
        path: 'mine',
        component: () => import('../views/mine/index.vue'),
        meta: { auth: true }
      }
    ]
  },
  {
    path: '/booking',
    component: () => import('../views/booking/index.vue'),
    meta: { auth: true }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('h5_token')
  if (to.meta.auth && !token) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  next()
})

export default router
