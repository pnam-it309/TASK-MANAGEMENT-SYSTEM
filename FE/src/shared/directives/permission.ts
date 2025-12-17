import { Directive } from 'vue';
import { useAuthStore } from '@/stores/auth.store';

export const permission: Directive = {
  mounted(el, binding) {
    const { value } = binding;
    const authStore = useAuthStore();
    
    if (value && value instanceof Array && value.length > 0) {
      const requiredRoles = value;
      // You might need to change 'hasRole' logic depending on your AuthStore implementation
      const hasPermission = authStore.user?.roles.some(role => requiredRoles.includes(role));

      if (!hasPermission) {
        // Remove element from DOM
        el.parentNode && el.parentNode.removeChild(el);
      }
    } else {
      throw new Error(`need roles! Like v-permission="['ADMIN','EDITOR']"`);
    }
  },
};
