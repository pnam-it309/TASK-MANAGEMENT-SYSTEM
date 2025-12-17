import { createRouter, createWebHistory } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';
import { authGuard, roleGuard } from './guards';
import MainLayout from '@/layouts/MainLayout.vue';

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/features/auth/pages/LoginPage.vue'),
    meta: { requiresAuth: false } // Default layout (likely blank or auth specific)
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/features/analytics/pages/DashboardPage.vue'),
    meta: { requiresAuth: true, layout: MainLayout }
  },
  {
    path: '/tasks',
    name: 'Tasks',
    component: () => import('@/features/tasks/pages/TaskBoardPage.vue'),
    meta: { requiresAuth: true, roles: ['USER', 'ADMIN', 'MANAGER'], layout: MainLayout }
  },
  // Fallback
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/shared/components/NotFound.vue')
  },
  {
    path: '/forbidden',
    name: 'Forbidden',
    component: () => import('@/shared/components/Forbidden.vue')
  }
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

// Register Global Guards
router.beforeEach(authGuard);
router.beforeEach(roleGuard);

export default router;
