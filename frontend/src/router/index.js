import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '工作台', icon: 'Odometer' }
      },
      {
        path: 'room-type',
        name: 'RoomType',
        component: () => import('../views/RoomType.vue'),
        meta: { title: '房间类型管理', icon: 'Grid' }
      },
      {
        path: 'room',
        name: 'Room',
        component: () => import('../views/Room.vue'),
        meta: { title: '房间管理', icon: 'House' }
      },
      {
        path: 'price',
        name: 'Price',
        component: () => import('../views/Price.vue'),
        meta: { title: '房价管理', icon: 'PriceTag' }
      },
      {
        path: 'check-in',
        name: 'CheckIn',
        component: () => import('../views/CheckIn.vue'),
        meta: { title: '入住管理', icon: 'UserFilled' }
      },
      {
        path: 'renewal',
        name: 'Renewal',
        component: () => import('../views/Renewal.vue'),
        meta: { title: '续房管理', icon: 'Timer' }
      },
      {
        path: 'consumption',
        name: 'Consumption',
        component: () => import('../views/Consumption.vue'),
        meta: { title: '消费管理', icon: 'ShoppingCart' }
      },
      {
        path: 'checkout',
        name: 'Checkout',
        component: () => import('../views/Checkout.vue'),
        meta: { title: '结账管理', icon: 'Wallet' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/Statistics.vue'),
        meta: { title: '查询统计', icon: 'DataAnalysis' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      },
      {
        path: 'user-manage',
        name: 'UserManage',
        component: () => import('../views/UserManage.vue'),
        meta: { title: '用户管理', icon: 'Setting', requireAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = (to.meta.title || '酒店管理系统') + ' - 酒店房间管理系统'
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  if (to.path !== '/login' && to.path !== '/register' && !userInfo) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && userInfo) {
    next('/dashboard')
  } else if (to.meta.requireAdmin && userInfo?.role !== 'ADMIN') {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
