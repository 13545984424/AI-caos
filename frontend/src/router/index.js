import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { requiresAuth: true, permissions: ['dashboard'] }
  },
  {
    path: '/goods/category',
    name: 'GoodsCategory',
    component: () => import('../views/goods/Category.vue'),
    meta: { requiresAuth: true, permissions: ['goods:category'] }
  },
  {
    path: '/goods/list',
    name: 'GoodsList',
    component: () => import('../views/goods/List.vue'),
    meta: { requiresAuth: true, permissions: ['goods:list'] }
  },
  {
    path: '/goods/price',
    name: 'GoodsPrice',
    component: () => import('../views/goods/Price.vue'),
    meta: { requiresAuth: true, permissions: ['goods:price'] }
  },
  {
    path: '/goods/barcode',
    name: 'GoodsBarcode',
    component: () => import('../views/goods/Barcode.vue'),
    meta: { requiresAuth: true, permissions: ['goods:barcode'] }
  },
  {
    path: '/inventory/query',
    name: 'InventoryQuery',
    component: () => import('../views/inventory/Query.vue'),
    meta: { requiresAuth: true, permissions: ['stock:query'] }
  },
  {
    path: '/inventory/alert',
    name: 'InventoryAlert',
    component: () => import('../views/inventory/Alert.vue'),
    meta: { requiresAuth: true, permissions: ['stock:alert'] }
  },
  {
    path: '/inventory/purchase',
    name: 'PurchaseOrder',
    component: () => import('../views/inventory/Purchase.vue'),
    meta: { requiresAuth: true, permissions: ['purchase:order'] }
  },
  {
    path: '/inventory/inbound',
    name: 'Inbound',
    component: () => import('../views/inventory/Inbound.vue'),
    meta: { requiresAuth: true, permissions: ['purchase:inbound'] }
  },
  {
    path: '/inventory/outbound',
    name: 'Outbound',
    component: () => import('../views/inventory/Outbound.vue'),
    meta: { requiresAuth: true, permissions: ['purchase'] }
  },
  {
    path: '/cashier',
    name: 'Cashier',
    component: () => import('../views/Cashier.vue'),
    meta: { requiresAuth: true, permissions: ['sale:cashier'] }
  },
  {
    path: '/sales/order',
    name: 'SalesOrder',
    component: () => import('../views/sales/Sale.vue'),
    meta: { requiresAuth: true, permissions: ['sale:order'] }
  },
  {
    path: '/sales/return',
    name: 'ReturnManagement',
    component: () => import('../views/sales/Return.vue'),
    meta: { requiresAuth: true, permissions: ['sale:return'] }
  },
  {
    path: '/report/sales',
    name: 'SalesReport',
    component: () => import('../views/report/Sales.vue'),
    meta: { requiresAuth: true, permissions: ['report:sale'] }
  },
  {
    path: '/report/profit',
    name: 'ProfitReport',
    component: () => import('../views/report/Profit.vue'),
    meta: { requiresAuth: true, permissions: ['report:profit'] }
  },
  {
    path: '/report/turnover',
    name: 'TurnoverReport',
    component: () => import('../views/report/Turnover.vue'),
    meta: { requiresAuth: true, permissions: ['report:turnover'] }
  },
  {
    path: '/report/trend',
    name: 'TrendReport',
    component: () => import('../views/report/Trend.vue'),
    meta: { requiresAuth: true, permissions: ['report:trend'] }
  },
  {
    path: '/report/visual',
    name: 'VisualReport',
    component: () => import('../views/report/Visual.vue'),
    meta: { requiresAuth: true, permissions: ['report:visual'] }
  },
  {
    path: '/system/user',
    name: 'UserManagement',
    component: () => import('../views/system/User.vue'),
    meta: { requiresAuth: true, permissions: ['system:user'] }
  },
  {
    path: '/system/role',
    name: 'RoleManagement',
    component: () => import('../views/system/Role.vue'),
    meta: { requiresAuth: true, permissions: ['system:role'] }
  },
  {
    path: '/system/member',
    name: 'MemberManagement',
    component: () => import('../views/system/Member.vue'),
    meta: { requiresAuth: true, permissions: ['member'] }
  },
  {
    path: '/system/settings',
    name: 'SystemSettings',
    component: () => import('../views/system/Settings.vue'),
    meta: { requiresAuth: true, permissions: ['system:settings'] }
  },
  {
    path: '/system/log',
    name: 'LogManagement',
    component: () => import('../views/system/Log.vue'),
    meta: { requiresAuth: true, permissions: ['system:log'] }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth !== false)

  if (requiresAuth && !token) {
    ElMessage.warning('请先登录')
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else if (requiresAuth && token) {
    const userPermissions = JSON.parse(localStorage.getItem('permissions') || '[]')
    const routePermissions = to.meta.permissions || []

    if (routePermissions.length === 0 || routePermissions.some(p => userPermissions.includes(p))) {
      next()
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router