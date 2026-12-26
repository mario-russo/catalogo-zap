import { defineRouter } from '#q-app';
import { createRouter, createWebHistory } from 'vue-router';
import routes from './routes';

export default defineRouter(() => {
  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,
    history: createWebHistory(import.meta.env.BASE_URL)
  });

  Router.beforeEach((to) => {
    const token = localStorage.getItem('vendazap_token');
    if (to.meta.requiresAuth && !token) {
      return { path: '/login', query: { redirect: to.fullPath } };
    }
    if ((to.path === '/login' || to.path === '/register') && token) {
      return { path: '/admin/dashboard' };
    }
    return true;
  });

  return Router;
});
