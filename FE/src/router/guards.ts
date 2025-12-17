import type { NavigationGuardNext, RouteLocationNormalized } from 'vue-router';
import { useAuthStore } from '@/stores/auth.store';

export const authGuard = (to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  const authStore = useAuthStore();
  
  // Check if route requires auth
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth);
  
  if (requiresAuth && !authStore.isAuthenticated) {
    // Redirect to login with redirect query param
    next({ name: 'Login', query: { redirect: to.fullPath } });
  } else {
    next();
  }
};

export const roleGuard = (to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  const authStore = useAuthStore();
  const requiredRoles = to.meta.roles as string[] | undefined;

  if (requiredRoles && requiredRoles.length > 0) {
    if (!authStore.user || !requiredRoles.some(role => authStore.user!.roles.includes(role))) {
      // User doesn't have permission
      console.warn('Access denied: Insufficient permissions');
      next({ name: 'Forbidden' }); // Ensure this route exists
      return;
    }
  }
  next();
};
