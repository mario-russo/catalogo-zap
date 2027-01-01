import type { RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/pages/LandingPage.vue')
  },
  {
    path: '/login',
    component: () => import('@/pages/LoginPage.vue')
  },
  {
    path: '/register',
    component: () => import('@/pages/RegisterPage.vue')
  },
  {
    path: '/loja/:slug',
    name: 'storefront',
    component: () => import('@/pages/StorefrontPage.vue')
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('@/pages/admin/DashboardPage.vue') },
      { path: 'orders', component: () => import('@/pages/admin/OrdersPage.vue') },
      { path: 'products', component: () => import('@/pages/admin/ProductsPage.vue') },
      { path: 'categories', component: () => import('@/pages/admin/CategoriesPage.vue') },
      { path: 'settings', component: () => import('@/pages/admin/StoreSettingsPage.vue') },
      { path: 'subscription', component: () => import('@/pages/admin/SubscriptionPage.vue') },
      {
        path: 'platform',
        component: () => import('@/pages/admin/PlatformAdminPage.vue'),
        meta: { requiresSuperAdmin: true }
      }
    ]
  },
  {
    path: '/:catchAll(.*)*',
    redirect: '/'
  }
];

export default routes;
